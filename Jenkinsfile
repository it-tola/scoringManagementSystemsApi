pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                        credentialsId: 'github-credencail',
                        url: 'https://github.com/genz-Dev-dev/scoringManagementSystemsApi.git'
            }
        }
    }
}