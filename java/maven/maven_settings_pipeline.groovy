pipeline {
    agent any

    environment {
        MAVEN_TOOL = 'Maven 3.8.8'
        SETTINGS_CRED_ID = 'my-maven-settings-xml-id'
    }

    tools {
        maven "${env.MAVEN_TOOL}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build with Custom Settings') {
            steps {
                configFileSync(fileId: "${env.SETTINGS_CRED_ID}", variable: 'MAVEN_SETTINGS_FILE') {
                    sh "mvn clean package -s \$MAVEN_SETTINGS_FILE"
                }
            }
        }
    }

    post {
        always {
            junit 'target/surefire-reports/*.xml'
            cleanWs()
        }
    }
}
