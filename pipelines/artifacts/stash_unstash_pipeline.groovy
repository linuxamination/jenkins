pipeline {
    agent none

    stages {
        stage('Build') {
            agent { label 'build-agent' }
            steps {
                echo 'Compiling binaries...'
                sh 'mkdir -p build && echo "binary-content" > build/app.bin'
                
                script {
                    stash name: 'compiled-binaries', includes: 'build/**'
                }
            }
        }

        stage('Test and Deploy') {
            agent { label 'deploy-agent' }
            steps {
                echo 'Unstashing binaries on the deployment agent...'
                unstash 'compiled-binaries'
                
                sh 'ls -la build/'
                echo 'Deploying application...'
            }
        }
    }

    post {
        always {
            cleanWs()
        }
    }
}
