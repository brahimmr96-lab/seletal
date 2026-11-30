pipeline {
    agent {
        label 'selenium-docker'
    }

    stages {
        stage('Test') {
            steps {
                sh 'mvn -B -ntp clean test -Dbrowser=chrome -Dheadless=true'
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/surefire-reports/**', allowEmptyArchive: true
        }
    }
}
