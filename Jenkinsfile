pipeline {

    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    parameters {

        choice(
            name: 'PLATFORM',
            choices: ['Android', 'iOS'],
            description: 'Select the mobile platform'
        )

        choice(
            name: 'EXECUTION_TARGET',
            choices: ['local', 'cloud'],
            description: 'Select the execution environment'
        )

        string(
            name: 'TEST_TAGS',
            defaultValue: '',
            description: 'Cucumber tags. Leave empty to execute all scenarios'
        )

        booleanParam(
            name: 'PARALLEL_ENABLED',
            defaultValue: false,
            description: 'Enable parallel device allocation'
        )

        string(
            name: 'THREAD_COUNT',
            defaultValue: '1',
            description: 'Number of scenarios to execute concurrently'
        )

        string(
            name: 'DEVICE_UDID',
            defaultValue: '',
            description: 'Device UDID for single-device execution'
        )

        string(
            name: 'DEVICE_UDIDS',
            defaultValue: '',
            description: 'Comma-separated device UDIDs for parallel execution'
        )

        string(
            name: 'RETRY_COUNT',
            defaultValue: '1',
            description: 'Maximum retry attempts for failed scenarios'
        )
    }

    stages {

        stage('Checkout') {
            steps {
                deleteDir()
                checkout scm
            }
        }

        stage('Parameter Validation') {
            steps {
                script {

                    if (!params.THREAD_COUNT.isInteger()) {
                        error('Thread count must be an integer')
                    }

                    if (params.THREAD_COUNT.toInteger() < 1) {
                        error('Thread count must be at least 1')
                    }

                    if (!params.PARALLEL_ENABLED &&
                            params.THREAD_COUNT.toInteger() > 1) {
                        error('Enable parallel execution when thread count is greater than 1')
                    }

                    if (!params.RETRY_COUNT.isInteger()) {
                        error('Retry count must be an integer')
                    }

                    if (params.RETRY_COUNT.toInteger() < 0) {
                        error('Retry count cannot be negative')
                    }

                    if (!(params.DEVICE_UDID ==~ /[a-zA-Z0-9_.:-]*/)) {
                        error('Invalid device UDID')
                    }

                    if (!(params.DEVICE_UDIDS ==~ /[a-zA-Z0-9_.:, -]*/)) {
                        error('Invalid device UDIDs')
                    }

                    if (!(params.TEST_TAGS ==~ /[a-zA-Z0-9_@() .-]*/)) {
                        error('Invalid Cucumber tag expression')
                    }

                    if (params.EXECUTION_TARGET == 'local' &&
                            params.PLATFORM == 'Android' &&
                            params.PARALLEL_ENABLED &&
                            !params.DEVICE_UDIDS.trim()) {
                        error('Device UDIDs are required for parallel execution')
                    }

                    if (params.EXECUTION_TARGET == 'local' &&
                            params.PLATFORM == 'iOS') {
                        error('Local iOS execution requires a macOS agent')
                    }

                    if (params.EXECUTION_TARGET == 'cloud') {
                        error('Cloud execution environment is not configured')
                    }

                    echo 'Build parameter validation completed successfully'
                }
            }
        }

       stage('Environment Validation') {
           steps {
               bat 'java -version'
               bat 'mvn -version'
               bat 'git --version'

               script {
                   if (params.EXECUTION_TARGET == 'local' &&
                           params.PLATFORM == 'Android') {

                       bat 'adb version'
                       bat 'adb devices -l'
                       bat 'appium --version'

                       bat 'curl.exe --fail --silent --show-error http://127.0.0.1:4723/status'
                   }
               }

               echo 'Environment validation completed successfully'
           }
       }

       stage('Build') {
           steps {
               bat 'mvn clean test-compile'
           }
       }

       stage('Test Execution') {
           steps {
               script {

                   def command = 'mvn test'

                   command += ' "-Dplatform=%PLATFORM%"'
                   command += ' "-Dexecution.target=%EXECUTION_TARGET%"'
                   command += ' "-Dparallel.enabled=%PARALLEL_ENABLED%"'
                   command += ' "-Dthread.count=%THREAD_COUNT%"'
                   command += ' "-Dretry.count=%RETRY_COUNT%"'

                   if (params.PARALLEL_ENABLED) {
                       command += ' "-Ddevice.udids=%DEVICE_UDIDS%"'
                   } else if (params.DEVICE_UDID.trim()) {
                       command += ' "-Dudid=%DEVICE_UDID%"'
                   }

                   if (params.TEST_TAGS.trim()) {
                       command += ' "-Dcucumber.filter.tags=%TEST_TAGS%"'
                   }

                   bat command
               }
           }
       }
    }

    post {
        always {

            junit(
                testResults: 'target/surefire-reports/TEST-*.xml',
                allowEmptyResults: true
            )

            publishHTML(target: [
                reportDir: 'target/cucumber-reports',
                reportFiles: 'cucumber.html',
                reportName: 'Cucumber Report',
                keepAll: true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])

            archiveArtifacts(
                artifacts: 'target/cucumber-reports/**/*, target/logs/**/*, target/surefire-reports/**/*',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'Automation execution completed successfully'
        }

        failure {
            echo 'Build failed. Please review the execution logs and reports'
        }
    }
}