pipeline {
    agent any

    triggers {
        upstream(
            upstreamProjects: 'upstream-job-name',
            threshold: hudson.model.Result.SUCCESS
        )
    }

    stages {
        stage('Initialize') {
            steps {
                echo "Pipeline triggered successfully by upstream job."
            }
        }

        stage('Build and Deploy') {
            steps {
                echo "Running downstream tasks..."
            }
        }
    }

    post {
        success {
            echo "Downstream pipeline completed successfully."
        }
        failure {
            echo "Downstream pipeline failed."
        }
    }
}
