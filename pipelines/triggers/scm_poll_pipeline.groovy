pipeline {
    agent any

    triggers {
        pollSCM('H/15 * * * *')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Test') {
            steps {
                echo 'Building and testing application...'
                sh 'echo "Running build..."'
            }
        }
    }

    post {
        always {
            cleanWs()
        }
    }
}
