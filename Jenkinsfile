pipeline {
    agent any

    tools {
        jdk 'jdk17'
        gradle 'gradle8'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Backend Test') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'gradle test'
                    } else {
                        bat 'gradle test'
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Backend Jenkins CI 성공: 테스트가 정상 완료되었습니다.'
        }
        failure {
            echo 'Backend Jenkins CI 실패: 콘솔 로그를 확인하세요.'
        }
    }
}

