pipeline {
    agent any

    options {
        timeout(time: 25, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
    }

    environment {
        // Docker Hub repository
        DOCKER_IMAGE = 'YOUR_DOCKERHUB_USERNAME/payment-service'

        // Jenkins Credentials ID
        DOCKER_CREDENTIALS_ID = 'dockerhub-credentials'
    }

    stages {

        stage('Checkout') {
            when {
                changeRequest target: 'master'
            }
            steps {
                echo "Building Pull Request #${env.CHANGE_ID}"
                echo "Target branch: ${env.CHANGE_TARGET}"

                checkout scm

                sh 'chmod +x gradlew'
            }
        }

        stage('Code Quality') {
            when {
                changeRequest target: 'master'
            }
            steps {
                echo 'Running Checkstyle and code quality checks...'

                sh './gradlew check -x test --no-daemon'
            }
        }

        stage('Build') {
            when {
                changeRequest target: 'master'
            }
            steps {
                echo 'Building application...'

                sh './gradlew assemble --no-daemon'
            }
        }

        stage('Unit Tests') {
            when {
                changeRequest target: 'master'
            }
            steps {
                echo 'Running unit tests...'

                sh './gradlew test --no-daemon'
            }
            post {
                always {
                    junit(
                        allowEmptyResults: true,
                        testResults: '**/build/test-results/test/*.xml'
                    )
                }
            }
        }

        stage('Docker Build') {
            when {
                changeRequest target: 'master'
            }
            steps {
                script {
                    def imageTag = "pr-${env.CHANGE_ID}-${env.BUILD_NUMBER}"
                    def fullImageName = "${DOCKER_IMAGE}:${imageTag}"

                    echo "Building Docker image: ${fullImageName}"

                    sh "docker build -t ${fullImageName} ."
                }
            }
        }

        stage('Docker Push') {
            when {
                changeRequest target: 'master'
            }
            steps {
                script {
                    def imageTag = "pr-${env.CHANGE_ID}-${env.BUILD_NUMBER}"
                    def fullImageName = "${DOCKER_IMAGE}:${imageTag}"

                    withCredentials([
                        usernamePassword(
                            credentialsId: "${DOCKER_CREDENTIALS_ID}",
                            usernameVariable: 'DOCKER_USER',
                            passwordVariable: 'DOCKER_PASS'
                        )
                    ]) {
                        sh '''
                            echo "$DOCKER_PASS" | docker login \
                                -u "$DOCKER_USER" \
                                --password-stdin
                        '''

                        sh "docker push ${fullImageName}"
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: Pipeline completed successfully!'
        }

        failure {
            echo 'FAILURE: Pipeline execution failed!'
        }

        always {
            sh 'docker logout || true'
            cleanWs()
        }
    }
}