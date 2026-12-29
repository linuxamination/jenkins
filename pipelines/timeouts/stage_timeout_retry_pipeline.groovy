pipeline {
    agent any

    options {
        timeout(time: 2, unit: 'HOURS')
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
    }

    environment {
        APP_NAME = 'resilient-service'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Test') {
            options {
                timeout(time: 30, unit: 'MINUTES')
            }
            steps {
                retry(3) {
                    script {
                        if (isUnix()) {
                            sh './gradlew clean build'
                        } else {
                            bat 'gradlew.bat clean build'
                        }
                    }
                }
            }
        }

        stage('Deploy to Staging') {
            options {
                timeout(time: 15, unit: 'MINUTES')
            }
            steps {
                retry(2) {
                    withCredentials([string(credentialsId: 'staging-api-token', variable: 'API_TOKEN')]) {
                        script {
                            echo "Deploying ${env.APP_NAME} to staging environment..."
                            // Add actual deployment command here
                            // sh "./deploy.sh --token ${API_TOKEN} --env staging"
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            cleanWs()
        }
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed after all retries and timeouts.'
        }
    }
}
