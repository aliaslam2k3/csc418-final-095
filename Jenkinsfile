pipeline {
    agent any

    environment {
        IMAGE_NAME = "shopcalc-95"
        CONTAINER_NAME = "shopcalc-95"
        APP_PORT = "8095"
        REG_NO = "FA23-BSE-095"
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }

        stage('Docker Image') {
            steps {
                sh "docker build -t ${IMAGE_NAME}:${BUILD_NUMBER} -t ${IMAGE_NAME}:latest ."
            }
        }

        stage('Approval') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    input message: 'Deploy to production?', ok: 'Deploy'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh """
                    docker stop ${CONTAINER_NAME} || true
                    docker rm ${CONTAINER_NAME} || true
                    docker run -d --name ${CONTAINER_NAME} \
                        -p ${APP_PORT}:8080 \
                        -e REG_NO=${REG_NO} \
                        ${IMAGE_NAME}:${BUILD_NUMBER}
                """
            }
        }

        stage('Smoke Test') {
            steps {
                sh 'sleep 3'
                sh """
                    RESULT1=\$(curl -s http://localhost:${APP_PORT}/score?x=5)
                    echo "score(5) = \$RESULT1"
                    [ "\$RESULT1" = "39" ] || { echo "FAIL: expected 39, got \$RESULT1"; exit 1; }

                    RESULT2=\$(curl -s http://localhost:${APP_PORT}/score?x=0)
                    echo "score(0) = \$RESULT2"
                    [ "\$RESULT2" = "4" ] || { echo "FAIL: expected 4, got \$RESULT2"; exit 1; }
                """
            }
        }
    }

    post {
        success {
            echo "SUCCESS: ShopCalc build #${BUILD_NUMBER} deployed on port ${APP_PORT}"
        }
        failure {
            echo "FAILURE: ShopCalc build #${BUILD_NUMBER} failed"
        }
        always {
            sh 'docker image prune -f || true'
        }
    }
}
