
pipeline {
    agent any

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
                sh './mvnw test'
            }
        }
    }
}
