pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'maven3.10.1'
    }

    environment {
        DOCKER_IMAGE = 'jenishad/student-docker-repo'
        DOCKER_TAG = "${BUILD_NUMBER}"

        // Jenkins Credentials IDs
        DOCKER_CREDENTIALS = 'docker-token'
        SSH_CREDENTIALS = 'ec2-ssh-key'

        EC2_USER = 'ubuntu'
        EC2_HOST = '172.31.2.161'

        CONTAINER_NAME = 'student-container'
        APP_PORT = '8084'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out source code...'
                checkout scm
            }
        }

        stage('Install Dependencies') {
             steps {
                 echo 'Building and installing Maven application...'
                 sh 'mvn clean install'
            }
        }

        stage('Build Docker Image') {
            steps {
                echo 'Building Docker image...'
                sh """
                    docker build -t ${DOCKER_IMAGE}:${DOCKER_TAG} .
                    docker tag ${DOCKER_IMAGE}:${DOCKER_TAG} ${DOCKER_IMAGE}:latest
                """
            }
        }

        stage('Push Docker Image') {
            steps {
                echo 'Pushing image to Docker Hub...'

                withCredentials([
                    usernamePassword(
                        credentialsId: "${DOCKER_CREDENTIALS}",
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login \
                            -u "$DOCKER_USER" --password-stdin

                        docker push ${DOCKER_IMAGE}:${DOCKER_TAG}
                        docker push ${DOCKER_IMAGE}:latest

                        docker logout
                    '''
                }
            }
        }

        stage('Deploy to EC2') {
            steps {
                echo 'Deploying application to EC2...'

                sshagent(credentials: ["${SSH_CREDENTIALS}"]) {

                    sh """
                        ssh -o StrictHostKeyChecking=accept-new \
                            ${EC2_USER}@${EC2_HOST} '
                            
                            docker pull ${DOCKER_IMAGE}:${DOCKER_TAG}

                            docker stop ${CONTAINER_NAME} || true
                            docker rm ${CONTAINER_NAME} || true

                            docker run -d \
                                --name ${CONTAINER_NAME} \
                                --restart unless-stopped \
                                -p ${APP_PORT}:${APP_PORT} \
                                ${DOCKER_IMAGE}:${DOCKER_TAG}

                            docker image prune -f
                        '
                    """
                }
            }
        }
        stage('Verify Deployment') {
            steps {
                echo 'Checking deployed container...'

                sshagent(credentials: ["${SSH_CREDENTIALS}"]) {
                    sh '''
                        ssh -o BatchMode=yes \
                            -o StrictHostKeyChecking=accept-new \
                            ${EC2_USER}@${EC2_HOST} \
                            "docker ps --filter name=${CONTAINER_NAME}"
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: Spring Boot application deployed successfully!'
        }

        failure {
            echo 'FAILED: CI/CD pipeline failed. Check Jenkins logs.'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}

