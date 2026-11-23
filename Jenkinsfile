pipeline {
    agent any

    // Tool names must match Manage Jenkins -> Tools (Atelier 3)
    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    // Start the build when GitHub sends a push event (webhook)
    triggers {
        githubPush()
    }

    options {
        skipDefaultCheckout(true)   // we do the checkout ourselves in the first stage
    }

    stages {

        stage('Checkout GitHub') {
            steps {
                checkout scm
            }
        }

        stage('Unit Tests') {
            steps {
                dir('backend') {
                    sh 'mvn clean test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package (target)') {
            steps {
                dir('backend') {
                    sh 'mvn package -DskipTests'
                }
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            }
        }
    }

    post {
        success {
            echo 'Build OK: backend/target/*.jar archived.'
        }
        failure {
            mail to: 'mohamedazizkalbousi@gmail.com',
                 subject: "FAILED: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: """The Jenkins build failed.

Job: ${env.JOB_NAME}
Build number: ${env.BUILD_NUMBER}
Details and console log: ${env.BUILD_URL}console
"""
        }
    }
}