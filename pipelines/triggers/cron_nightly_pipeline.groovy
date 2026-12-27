pipeline {
    agent any

    triggers {
        cron('H 2 * * *')
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '30'))
        timeout(time: 2, unit: 'HOURS')
        timestamps()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Building nightly release...'
                sh './gradlew clean build'
            }
        }

        stage('Test') {
            steps {
                echo 'Running automated tests...'
                sh './gradlew test'
            }
        }

        stage('Publish') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'artifact-repo-credentials', passwordVariable: 'REPO_PASSWORD', usernameVariable: 'REPO_USER')]) {
                    echo 'Publishing nightly artifacts...'
                    sh './gradlew publish -Porg.gradle.internal.publish.checksums.excludes=true'
                }
            }
        }
    }

    post {
        success {
            echo 'Nightly build completed successfully.'
        }
        failure {
            echo 'Nightly build failed! Triggering notifications...'
            // Add notification step here, e.g., slackSend or emailext
        }
        always {
            cleanWs()
        }
    }
}
