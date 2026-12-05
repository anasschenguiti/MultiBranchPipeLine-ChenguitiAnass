pipeline {
    agent any

    stages {
        stage('Info') {
            steps {
                echo "Branche en cours : ${env.BRANCH_NAME}"
            }
        }
        stage('Build') {
            steps {
                sh 'java -version'
                sh 'mkdir -p out'
                sh 'javac -d out app/src/*.java'
            }
        }
        stage('Test') {
            steps {
                sh 'java -cp out AppTest'
            }
        }
        stage('Run') {
            steps {
                sh 'java -cp out App'
            }
        }
        stage('Package') {
            steps {
                sh 'jar cfe app.jar App -C out .'
                archiveArtifacts artifacts: 'app.jar', fingerprint: true
            }
        }
        stage('Deploy') {
            when { branch 'main' }
            steps {
                echo 'Déploiement (simulé) : uniquement sur la branche main'
            }
        }
    }

    post {
        success { echo "Pipeline OK sur ${env.BRANCH_NAME}" }
        failure { echo "Pipeline en échec sur ${env.BRANCH_NAME}" }
    }
}