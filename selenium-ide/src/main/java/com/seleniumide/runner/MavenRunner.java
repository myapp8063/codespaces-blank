package com.seleniumide.runner;

import org.apache.maven.cli.MavenCli;
import java.io.File;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.util.function.Consumer;

public class MavenRunner {

    private final File projectDir;
    private final Consumer<String> logger;

    public MavenRunner(File projectDir, Consumer<String> logger) {
        this.projectDir = projectDir;
        this.logger = logger;
    }

    public boolean run() {
        logger.accept("[INFO] Using embedded Maven to build project...");

        // Capture all output to a byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);

        // Store original streams to restore them later
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        System.setOut(ps);
        System.setErr(ps);

        int result = -1;
        try {
            logger.accept("[INFO] Setting system property 'maven.multiModuleProjectDirectory' to: " + projectDir.getAbsolutePath());
            System.setProperty("maven.multiModuleProjectDirectory", projectDir.getAbsolutePath());

            logger.accept("[INFO] All system properties:");
            System.getProperties().forEach((key, value) ->
                logger.accept("[PROP] " + key + ": " + value)
            );
            
            MavenCli cli = new MavenCli();
            result = cli.doMain(new String[]{"clean", "install", "-DskipTests"},
                                    projectDir.getAbsolutePath(),
                                    ps, ps);
        } finally {
            // Restore original streams
            System.setOut(originalOut);
            System.setErr(originalErr);
            
            // Flush and log captured output
            ps.flush();
            String capturedOutput = baos.toString();
            // Split by lines and log each one to avoid flooding the UI thread
            for (String line : capturedOutput.split("\\R")) {
                logger.accept(line);
            }
        }

        if (result != 0) {
            logger.accept("[ERROR] Embedded Maven build failed. See logs above for details. Exit code: " + result);
            return false;
        }

        logger.accept("[INFO] Embedded Maven build successful.");
        return true;
    }
}