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
            description: 'Optional device UDID for single-device execution'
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

                    if (params.PARALLEL_ENABLED) {

                        if (params.EXECUTION_TARGET != 'local' ||
                                params.PLATFORM != 'Android') {
                            error('Parallel device allocation is currently supported only for local Android execution')
                        }

                        if (!params.DEVICE_UDIDS.trim()) {
                            error('Device UDIDs are required for parallel execution')
                        }

                        def devices = params.DEVICE_UDIDS.split(',', -1)

                        if (params.THREAD_COUNT.toInteger() > devices.length) {
                            error('Thread count cannot exceed the number of configured devices')
                        }
                    }

                    echo 'Build parameter validation completed successfully'
                }
            }
        }

        stage('Environment Validation') {
            when {
                expression {
                    params.EXECUTION_TARGET == 'local'
                }
            }

            steps {
                script {

                    if (params.PLATFORM == 'Android') {

                        executeCommand('adb devices -l')

                    } else if (params.PLATFORM == 'iOS') {

                        if (!isUnix()) {
                            error('Local iOS execution requires macOS')
                        }

                        sh 'test "$(uname -s)" = Darwin'

                        executeCommand('xcrun simctl list devices')
                    }

                    if (isUnix()) {
                        sh 'curl --fail --silent --show-error --max-time 15 http://127.0.0.1:4723/status'
                    } else {
                        bat 'curl.exe --fail --silent --show-error --max-time 15 http://127.0.0.1:4723/status'
                    }

                    echo 'Environment validation completed successfully'
                }
            }
        }

        stage('Build') {
            steps {
                script {
                    executeCommand('mvn clean test-compile')
                }
            }
        }

        stage('Test Execution') {
            steps {
                script {

                    def command = 'mvn test'

                    command += " \"-Dplatform.name=${params.PLATFORM}\""
                    command += " \"-Dexecution.target=${params.EXECUTION_TARGET}\""
                    command += " \"-Dparallel.enabled=${params.PARALLEL_ENABLED}\""
                    command += " \"-Dthread.count=${params.THREAD_COUNT.toInteger()}\""
                    command += " \"-Dretry.count=${params.RETRY_COUNT.toInteger()}\""

                    if (params.EXECUTION_TARGET == 'local') {
                        if (params.PARALLEL_ENABLED) {
                            command += " \"-Ddevice.udids=${params.DEVICE_UDIDS}\""
                        } else if (params.DEVICE_UDID.trim()) {
                            command += " \"-Ddevice.udid=${params.DEVICE_UDID}\""
                        }
                    }
                    if (params.TEST_TAGS.trim()) {
                        command += " \"-Dcucumber.filter.tags=${params.TEST_TAGS}\""
                    }
                    executeCommand(command)
                }
            }
        }
    }

    post {
        always {

            archiveArtifacts(
                artifacts: 'target/cucumber-reports/**/*, target/logs/**/*, target/surefire-reports/**/*,target/screenshots/**/*',
                allowEmptyArchive: true
            )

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
        }

        success {
            echo 'Automation execution completed successfully'
        }

        failure {
            echo 'Build failed. Please review the execution logs and reports'
        }
    }
}

def executeCommand(String command) {

    if (isUnix()) {
        sh command
    } else {
        bat command
    }
}