
pipeline {
    agent {
        label 'bkagent-linux'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Downloading Worklink source code...'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Building Worklink application...'
                sh './mvnw clean package -DskipTests'
            }
        }

        stage('Test') {
            steps {
                echo 'Running application tests...'

                withEnv([
                    'SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/store_api'
                ]) {
                    sh './mvnw test'
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                echo 'Building Worklink Docker image using BuildKit...'

                sh '''
                    buildctl \
                        --addr tcp://127.0.0.1:1234 \
                        --tlsservername buildkit \
                        --tlscacert /home/yashi/jenkins-agent-2/buildkit-certs/ca.pem \
                        --tlscert /home/yashi/jenkins-agent-2/buildkit-certs/client-cert.pem \
                        --tlskey /home/yashi/jenkins-agent-2/buildkit-certs/client-key.pem \
                        build \
                        --no-cache \
                        --frontend dockerfile.v0 \
                        --local context=. \
                        --local dockerfile=. \
                        --opt filename=Dockerfile \
                        --output type=oci,name=docker.io/library/worklink:ci,dest=worklink-image.tar
                '''
            }
        }

        stage('Archive Docker Image') {
            steps {
                echo 'Archiving Worklink image...'

                archiveArtifacts(
                    artifacts: 'worklink-image.tar',
                    fingerprint: true
                )
            }
        }

        stage('Deploy to Docker Compose') {
            steps {
                echo 'Deploying Worklink automatically...'

                sh '''
                    set -eu

                    DEPLOY_DIR="/mnt/f/spring-api-starter store/ecom"
                    IMAGE="worklink:ci"
                    BACKUP_IMAGE="worklink:rollback:${BUILD_NUMBER}"

                    cd "$DEPLOY_DIR"

                    echo "Checking deployment configuration..."

                    test -r .env
                    docker compose config --quiet

                    echo "Backing up currently deployed image..."

                    docker image inspect "$IMAGE" >/dev/null
                    docker tag "$IMAGE" "$BACKUP_IMAGE"

                    echo "Importing new BuildKit image into Docker..."

                    if ! skopeo copy \
                        "oci-archive:${WORKSPACE}/worklink-image.tar" \
                        "docker-daemon:${IMAGE}"; then

                        echo "Image import failed. Restoring previous image..."
                        docker tag "$BACKUP_IMAGE" "$IMAGE"
                        exit 1
                    fi

                    echo "Starting updated API container..."

                    if ! docker compose up -d --no-deps api; then
                        echo "Deployment command failed."
                        docker tag "$BACKUP_IMAGE" "$IMAGE"
                        docker compose up -d --no-deps api || true
                        exit 1
                    fi

                    echo "Waiting for API health check..."

                    HEALTHY=false

                    for attempt in $(seq 1 60); do

                        STATUS=$(docker inspect \
                            --format='{{if .State.Health}}{{.State.Health.Status}}{{else}}no-healthcheck{{end}}' \
                            worklink-api-container 2>/dev/null || echo missing)

                        echo "Health check ${attempt}/60: ${STATUS}"

                        if [ "$STATUS" = "healthy" ]; then
                            HEALTHY=true
                            break
                        fi

                        if [ "$STATUS" = "unhealthy" ] || [ "$STATUS" = "missing" ]; then
                            break
                        fi

                        sleep 5
                    done

                    if [ "$HEALTHY" = "true" ]; then
                        echo "Deployment successful!"
                        docker image inspect "$IMAGE" --format 'Deployed image: {{.Id}}'
                        exit 0
                    fi

                    echo "New deployment failed health verification."
                    echo "Recent API logs:"
                    docker logs --tail 80 worklink-api-container || true

                    echo "Rolling back to previous image..."

                    docker tag "$BACKUP_IMAGE" "$IMAGE"

                    docker compose up -d --no-deps api || true

                    for attempt in $(seq 1 24); do

                        STATUS=$(docker inspect \
                            --format='{{if .State.Health}}{{.State.Health.Status}}{{else}}no-healthcheck{{end}}' \
                            worklink-api-container 2>/dev/null || echo missing)

                        echo "Rollback health check ${attempt}/24: ${STATUS}"

                        if [ "$STATUS" = "healthy" ]; then
                            echo "Previous version successfully restored."
                            break
                        fi

                        sleep 5
                    done

                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo 'Worklink CI/CD pipeline and deployment completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check the failed stage and console output.'
        }
    }
}
