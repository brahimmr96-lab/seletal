pipeline {
    agent {
        label 'selenium-docker'
    }

    options {
        skipDefaultCheckout(true)
    }

    stages {
        stage('Clone') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B -ntp clean test-compile -DskipTests'
            }
        }

        stage('Execute Tests') {
            steps {
                sh 'mvn -B -ntp test -Dbrowser=chrome -Dheadless=true -Dgrid.url=http://selenium-grid:4444/wd/hub'
            }
        }

        stage('Generate Report') {
            steps {
                sh 'python3 scripts/generate-cucumber-report.py'
                allure allureVersion: '3', includeProperties: false, results: [[path: 'target/allure-results']]
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/cucumber-report.html,target/cucumber-report.css,target/cucumber-report.json,target/allure-results/**,target/surefire-reports/**', allowEmptyArchive: true
        }
    }
}
