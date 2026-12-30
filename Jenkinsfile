pipeline {
    agent any

    tools {
        jdk 'MyJdk'
        maven 'MyMVN'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    parameters {
        choice(
            name: 'TEST_SUITE',
            choices: ['Registration', 'Login', 'Both'],
            description: 'Select which test cases to execute.'
        )

        choice(
            name: 'BROWSER',
            choices: ['chrome', 'edge'],
            description: 'Select the browser for execution.'
        )
    }

    stages {
        stage('Verify Environment') {
            steps {
                script {
                    if (isUnix()) {
                        error('This pipeline supports Windows agents only.')
                    }
                }

                echo 'Checking Java and Maven configuration'
                bat 'java -version'
                bat 'mvn -version' 
                bat 'whoami'
                bat 'echo TEMP=%TEMP%'
                bat 'echo USERPROFILE=%USERPROFILE%'
            }
        }

        stage('Checkout Source Code') {
            steps {
                checkout scm
            }
        }

        stage('Execute Selected Test Suite') {
            steps {
                script {
                    def suiteFile = ''

                    if (params.TEST_SUITE == 'Registration') {
                        suiteFile = 'testng-jenkins-registration.xml'
                    } else if (params.TEST_SUITE == 'Login') {
                        suiteFile = 'testng-jenkins-login.xml'
                    } else if (params.TEST_SUITE == 'Both') {
                        suiteFile = 'testng-jenkins-both.xml'
                    }

                    echo "Selected Test Suite: ${params.TEST_SUITE}"
                    echo "Selected Browser: ${params.BROWSER}"

                    if (params.TEST_SUITE == 'Login') {
                        withCredentials([
                            file(
                                credentialsId: 'jpetstore-login-testdata',
                                variable: 'LOGIN_DATA_FILE'
                            )
                        ]) {
                            try {
                                bat '''
                                    if not exist "testData" mkdir "testData"
                                    copy /Y "%LOGIN_DATA_FILE%" "testData\\LoginTestCases.xlsx"
                                '''

                                bat """
                                    mvn -B clean verify -Dos=Windows -Dbrowser=${params.BROWSER} -Dtestng.suite=${suiteFile}
                                """
                            } finally {
                                bat '''
                                    if exist "testData\\LoginTestCases.xlsx" del /F /Q "testData\\LoginTestCases.xlsx"
                                '''
                            }
                        }
                    } else {
                        bat """
                            mvn -B clean verify -Dos=Windows -Dbrowser=${params.BROWSER} -Dtestng.suite=${suiteFile}
                        """
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts(
                artifacts: 'reports/**/*.html, Allure-Reports/**/*, target/surefire-reports/**/*',
                allowEmptyArchive: true
            )

            echo 'Jenkins pipeline execution completed.'
        }

        success {
            echo 'JPetStore test execution completed successfully!'
        }

        failure {
            echo 'Jenkins pipeline failed. Check Console Output and reports.'
        }
    }
}
