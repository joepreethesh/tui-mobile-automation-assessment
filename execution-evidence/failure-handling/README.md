# Intentional Failure and Retry Verification

## Purpose

This execution was performed to verify the framework's retry mechanism, failure screenshot capture and driver cleanup.

## Test Approach

The expected validation message in the test data was intentionally changed from `Required` to `Invalid` to trigger an assertion failure.

## Expected Behaviour

- The scenario fails due to an assertion mismatch.
- RetryAnalyzer triggers the configured retry attempt.
- A new driver session is initialized for the retry.
- Failure screenshots and execution logs are captured.
- Driver sessions are closed after each attempt.
- The build reports failure after the configured retry attempts are exhausted.

## Conclusion

The BUILD FAILURE in this evidence is intentional and is not an unexpected regression failure.

The original test data was restored after verification. This evidence is maintained separately from the successful sequential and parallel regression execution evidence.