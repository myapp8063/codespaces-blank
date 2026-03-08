package com.unifiedteststudio.integrations.spi;

/**
 * An interface for a runnable test module that can be discovered at runtime.
 * Implementations of this interface are responsible for parsing their own
 * specific arguments and executing the relevant tests.
 */
public interface ITestRunner {

    /**
     * Gets the unique identifier for this test runner (e.g., "etl", "selenium").
     * This is used by the CLI to find the correct runner.
     * @return The unique type name for this runner.
     */
    String getType();

    /**
     * Executes the test run.
     * @param args The command-line arguments specific to this test runner.
     * @throws Exception if an error occurs during execution.
     */
    void run(String... args) throws Exception;

}
