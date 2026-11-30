pipeline {
    agent {
        label 'selenium-docker'
    }

    stages {
        stage('Test') {
            steps {
                sh 'mvn -B -ntp clean test -Dbrowser=chrome -Dheadless=true -Dgrid.url=http://selenium-grid:4444/wd/hub'
            }
        }
    }

    post {
        always {
            sh 'python3 scripts/generate-cucumber-report.py'
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/cucumber-report.html,target/cucumber-report.css,target/cucumber-report.json,target/surefire-reports/**', allowEmptyArchive: true
        }
    }
}
