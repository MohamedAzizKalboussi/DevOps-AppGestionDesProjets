pipeline {
    agent any

    // Tool names must match Manage Jenkins -> Tools
    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    triggers {
        githubPush()
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
        // keep the VM disk clean: 5 builds, jars of the last 2 only
        buildDiscarder(logRotator(numToKeepStr: '5', artifactNumToKeepStr: '2'))
    }

    environment {
        DOCKER_IMAGE = 'mohamedazizkalboussi/backend-gestion-projets'
        // pinned scanner version (see SonarSource docs)
        SONAR_SCANNER_GOAL = 'org.sonarsource.scanner.maven:sonar-maven-plugin:5.7.0.6970:sonar'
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
                    // also produces target/site/jacoco/jacoco.xml (coverage)
                    sh 'mvn -B -ntp clean test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        // Analysis + Quality Gate in one stage: the scanner itself waits for the gate result
        // (sonar.qualitygate.wait=true), so no webhook from SonarQube to Jenkins is needed.
        stage('SonarQube Analysis + Quality Gate') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        // the token is read from the SONAR_TOKEN env variable (never written in a file)
                        sh '''
                            SONAR_TOKEN="$SONAR_AUTH_TOKEN" mvn -B -ntp $SONAR_SCANNER_GOAL \
                                -Dsonar.qualitygate.wait=true \
                                -Dsonar.qualitygate.timeout=300
                        '''
                    }
                }
            }
        }

        // Only reached if the Quality Gate passed
        stage('Package (target)') {
            steps {
                dir('backend') {
                    sh 'mvn -B -ntp package -DskipTests'
                }
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh 'docker build -t $DOCKER_IMAGE:$BUILD_NUMBER -t $DOCKER_IMAGE:latest .'
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        docker push $DOCKER_IMAGE:$BUILD_NUMBER
                        docker push $DOCKER_IMAGE:latest
                    '''
                }
            }
            post {
                always {
                    sh 'docker logout || true'
                    sh 'docker rmi $DOCKER_IMAGE:$BUILD_NUMBER || true'
                    sh 'docker image prune -f || true'
                }
            }
        }
    }

    post {
        success {
            echo 'Build OK: tests + SonarQube Quality Gate passed, jar archived, image pushed.'
        }
        failure {
            emailext to: 'mohamedazizkalbousi@gmail.com',
                     subject: "FAILED: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                     body: """The Jenkins build failed.

Job: ${env.JOB_NAME}
Build number: ${env.BUILD_NUMBER}
Details and console log: ${env.BUILD_URL}console
"""
        }
    }
}
