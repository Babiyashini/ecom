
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
                echo 'Saving Worklink OCI image as a Jenkins artifact...'

                archiveArtifacts(
                    artifacts: 'worklink-image.tar',
                    fingerprint: true
                )
            }
        }
    }
}
