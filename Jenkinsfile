def runCommand(String command) {
    if (isUnix()) {
        sh command
    } else {
        bat command
    }
}

pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    environment {
        DOCKER_IMAGE = 'abdullah22hel/pakettimies'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Test') {
            environment {
                DB_URL = 'jdbc:h2:mem:pakettimies;MODE=MariaDB;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1'
                DB_USERNAME = 'sa'
                DB_PASSWORD = ''
            }
            steps {
                script {
                    if (isUnix()) {
                        sh 'xvfb-run -a -s "-screen 0 1280x1024x24" mvn -B clean verify'
                    } else {
                        bat 'mvn -B clean verify'
                    }
                }
            }
            post {
                always {
                    script {
                        runCommand('mvn -B jacoco:report')
                    }
                    junit 'target/surefire-reports/*.xml'
                    recordCoverage(
                        tools: [[parser: 'JACOCO', pattern: 'target/site/jacoco/jacoco.xml']]
                    )
                    archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
                }
            }
        }

        stage('SonarQube Analysis') {
                    steps {
                        withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                            script {
                                def host = isUnix() ? 'http://host.docker.internal:9000' : 'http://localhost:9000'
                                def goal = 'org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar'
                                def options = "-Dsonar.projectKey=pakettimies -Dsonar.host.url=${host} " +
                                    "-Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml"
                                if (isUnix()) {
                                    sh "mvn -B ${goal} ${options} -Dsonar.login=\$SONAR_TOKEN"
                                } else {
                                    bat "mvn -B ${goal} ${options} -Dsonar.login=%SONAR_TOKEN%"
                                }
                            }
                        }
                    }
                }

        stage('Build and Push Multi-Platform Docker Image') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {
                    script {
                        if (isUnix()) {
                            sh '''
                                set -eu
                                test -n "$DOCKER_IMAGE"
                                docker buildx version

                                set +x
                                export DOCKER_CONFIG="$(mktemp -d)"
                                trap 'rm -rf "$DOCKER_CONFIG"' EXIT

                                docker buildx create \
                                    --name multiplatform \
                                    --driver docker-container \
                                    --use || docker buildx use multiplatform

                                docker buildx inspect --bootstrap

                                printf '%s' "$DOCKER_PASSWORD" | docker login \
                                    --username "$DOCKER_USERNAME" \
                                    --password-stdin

                                docker buildx build \
                                    --builder multiplatform \
                                    --platform linux/amd64,linux/arm64 \
                                    --tag "$DOCKER_IMAGE:latest" \
                                    --push .
                            '''
                        } else {
                            bat 'docker buildx version'
                            bat '@echo %DOCKER_PASSWORD%| docker login --username %DOCKER_USERNAME% --password-stdin'
                            bat 'docker buildx create --name multiplatform --driver docker-container --use || docker buildx use multiplatform'
                            bat 'docker buildx inspect --bootstrap'
                            bat 'docker buildx build --builder multiplatform --platform linux/amd64,linux/arm64 --tag %DOCKER_IMAGE%:latest --push .'
                            bat 'docker logout'
                        }
                    }
                }
            }
        }
    }
}
