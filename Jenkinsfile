pipeline {
    agent any

    environment {
        APP      = 'shopcalc-95'
        APP_PORT = '8095'            // 8000 + 95
        REG_NO   = 'FA23-BSE-095'
    }

    options {
        timestamps()
        disableConcurrentBuilds()    // two builds must not deploy at the same time
        buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '5'))
    }

    triggers {
        pollSCM('H/2 * * * *')       // ask GitHub for new commits about every 2 minutes
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {             // publish the report even when tests fail
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }

        stage('Docker Image') {
            steps {
                sh 'docker build -t "$APP:$BUILD_NUMBER" .'
            }
        }

        stage('Approve') {
            steps {
                timeout(time: 15, unit: 'MINUTES') {
                    input message: "Deploy ${env.APP}:${env.BUILD_NUMBER} to port ${env.APP_PORT}?", ok: 'Deploy'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f "$APP" || true
                    docker run -d --name "$APP" \
                        --restart unless-stopped \
                        --memory 256m \
                        -e REG_NO="$REG_NO" \
                        -p "$APP_PORT:8080" \
                        "$APP:$BUILD_NUMBER"
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    check() {
                        actual=$(curl -fsS --retry 10 --retry-delay 2 --retry-all-errors \
                            "http://localhost:$APP_PORT/score?x=$1")
                        if [ "$actual" != "$2" ]; then
                            echo "SMOKE TEST FAILED: score($1) returned '$actual', expected $2"
                            exit 1
                        fi
                        echo "score($1) = $actual OK"
                    }
                    check 5 39
                    check 10 74
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: ${env.APP}:${env.BUILD_NUMBER} is live on port ${env.APP_PORT}"
        }
        failure {
            echo "FAILURE: build ${env.BUILD_NUMBER} failed. Open the first red stage to see why."
        }
        aborted {
            echo "ABORTED: build ${env.BUILD_NUMBER} was not approved, so nothing was deployed."
        }
        cleanup {
            // Removes this project's images that no container uses. The live one is kept.
            sh 'docker image prune -af --filter "label=app=$APP"'
        }
    }
}
