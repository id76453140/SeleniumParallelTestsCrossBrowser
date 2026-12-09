def runCmd(String cmd, boolean ignoreFail = false) {
    int status = isUnix()
        ? sh(script: cmd, returnStatus: true)
        : bat(script: cmd, returnStatus: true)
    if (status != 0 && !ignoreFail) {
        error("Command failed (exit ${status}): ${cmd}")
    }
}

pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 20, unit: 'MINUTES')
        disableConcurrentBuilds()
    }

    environment {
        COMPOSE_PROJECT_NAME = "qa${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                deleteDir()
                checkout scm
            }
        }

        stage('Start Selenium Grid') {
            steps {
                script {
                    runCmd('docker compose up -d --build selenium-hub chrome firefox edge')
                }
            }
        }

        stage('Run tests') {
            steps {
                script {
                    runCmd("docker compose run --name ${env.COMPOSE_PROJECT_NAME}-tests tests")
                }
            }
        }
    }

    post {
        always {
            script {
                runCmd("docker cp ${env.COMPOSE_PROJECT_NAME}-tests:/apps/qa/target ./target", true)
                runCmd("docker rm -f ${env.COMPOSE_PROJECT_NAME}-tests", true)
                runCmd('docker compose down -v --remove-orphans', true)
            }
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts artifacts: 'target/surefire-reports/**', allowEmptyArchive: true
        }
    }
}