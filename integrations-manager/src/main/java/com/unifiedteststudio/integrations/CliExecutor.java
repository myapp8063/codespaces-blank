package com.unifiedteststudio.integrations;

import com.unifiedteststudio.integrations.spi.ITestRunner;

import java.util.Arrays;
import java.util.ServiceLoader;
import java.util.stream.StreamSupport;

public class CliExecutor {

    public static void main(String[] args) {
        if (args.length < 2 || !args[0].equalsIgnoreCase("--type")) {
            System.err.println("Usage: java -jar integrations-manager.jar --type <runner_type> [options]");
            System.err.println("Example: java -jar integrations-manager.jar --type etl --testcase \"My Test\"");
            System.exit(1);
        }

        String runnerType = args[1];
        String[] runnerArgs = Arrays.copyOfRange(args, 2, args.length);

        // Use ServiceLoader to find the appropriate test runner
        ServiceLoader<ITestRunner> loader = ServiceLoader.load(ITestRunner.class);

        ITestRunner runner = StreamSupport.stream(loader.spliterator(), false)
            .filter(r -> r.getType().equalsIgnoreCase(runnerType))
            .findFirst()
            .orElse(null);

        if (runner == null) {
            System.err.println("Error: No test runner found for type '" + runnerType + "'.");
            System.err.println("Ensure the appropriate test module (e.g., etltesting-ide) is on the classpath and is configured as a service provider.");
            System.exit(1);
        }

        try {
            System.out.println("Delegating to '" + runnerType + "' test runner...");
            runner.run(runnerArgs);
            System.out.println("'" + runnerType + "' runner finished successfully.");
        } catch (Exception e) {
            System.err.println("\nAn error occurred during execution by runner '" + runnerType + "':");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
