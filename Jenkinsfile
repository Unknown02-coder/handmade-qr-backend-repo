pipeline {
    agent any

    parameters {
        string(name: 'DOCKER_NAMESPACE', defaultValue: 'your-dockerhub-username', description: 'Docker Hub username or organization')
    }

    environment {
        IMAGE_NAME = 'handmade-qr-backend'
        IMAGE_TAG = "${env.BUILD_NUMBER}"
        LATEST_TAG = 'latest'
        DOCKER_CREDENTIALS_ID = 'docker-hub-credentials'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Test Backend') {
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew clean test'
                    } else {
                        bat 'gradlew.bat clean test'
                    }
                }
            }
        }

        stage('Build Backend Artifact') {
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew bootJar'
                    } else {
                        bat 'gradlew.bat bootJar'
                    }
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                script {
                    def image = "${params.DOCKER_NAMESPACE}/${IMAGE_NAME}:${IMAGE_TAG}"
                    def latest = "${params.DOCKER_NAMESPACE}/${IMAGE_NAME}:${LATEST_TAG}"

                    if (isUnix()) {
                        sh "docker build -t ${image} -t ${latest} ."
                    } else {
                        bat "docker build -t ${image} -t ${latest} ."
                    }
                }
            }
        }

        stage('Push Docker Image') {
            steps {
                withCredentials([usernamePassword(credentialsId: "${DOCKER_CREDENTIALS_ID}", usernameVariable: 'DOCKER_USERNAME', passwordVariable: 'DOCKER_PASSWORD')]) {
                    script {
                        def image = "${params.DOCKER_NAMESPACE}/${IMAGE_NAME}:${IMAGE_TAG}"
                        def latest = "${params.DOCKER_NAMESPACE}/${IMAGE_NAME}:${LATEST_TAG}"

                        if (isUnix()) {
                            sh """
                                echo "\$DOCKER_PASSWORD" | docker login -u "\$DOCKER_USERNAME" --password-stdin
                                docker push ${image}
                                docker push ${latest}
                                docker logout
                            """
                        } else {
                            bat """
                                echo %DOCKER_PASSWORD% | docker login -u %DOCKER_USERNAME% --password-stdin
                                docker push ${image}
                                docker push ${latest}
                                docker logout
                            """
                        }
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Backend Docker CI success: tests, image build, and Docker Hub push completed.'
        }
        failure {
            echo 'Backend Docker CI failed: check the Jenkins console log.'
        }
        always {
            junit allowEmptyResults: true, testResults: 'build/test-results/test/*.xml'
        }
    }
}
