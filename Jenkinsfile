
pipeline {
    agent {
        label 'bkagent-final'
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

                withEnv(['SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/store_api']) {
                    sh './mvnw test'
                }
            }
        }
    }
}
