pipeline {
    agent any

    environment {
        APP_NAME = 'my-monolith-app'
    }

    stages {
        stage('Build Upstream Artifact') {
            steps {
                echo 'Building the upstream artifact...'
                sh 'echo "version-1.0.${BUILD_NUMBER}" > artifact.txt'
                
                // Fingerprint the artifact to track its usage in downstream jobs
                fingerprint 'artifact.txt'
            }
        }

        stage('Archive Artifact') {
            steps {
                archiveArtifacts artifacts: 'artifact.txt', fingerprint: true
            }
        }

        stage('Trigger Downstream') {
            steps {
                echo 'Triggering downstream build and passing the fingerprinted artifact...'
                build job: 'downstream-consumer-job',
                      parameters: [string(name: 'UPSTREAM_BUILD_NUMBER', value: "${BUILD_NUMBER}")]
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully and artifact has been fingerprinted.'
        }
    }
}
