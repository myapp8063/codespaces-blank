package com.seleniumide.inspector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class FileChangePollingService {

    private static final Logger logger = LoggerFactory.getLogger(FileChangePollingService.class);
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final File fileToWatch;
    private final Consumer<File> onFileChanged;
    private long lastModified;

    public FileChangePollingService(File fileToWatch, Consumer<File> onFileChanged) {
        this.fileToWatch = fileToWatch;
        this.onFileChanged = onFileChanged;
        this.lastModified = fileToWatch.lastModified();
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::checkForChanges, 0, 2, TimeUnit.SECONDS);
        logger.info("Started polling for changes in file: {}", fileToWatch.getAbsolutePath());
    }

    public void stop() {
        scheduler.shutdown();
        logger.info("Stopped polling for changes in file: {}", fileToWatch.getAbsolutePath());
    }

    private void checkForChanges() {
        long currentLastModified = fileToWatch.lastModified();
        if (currentLastModified > lastModified) {
            logger.info("File change detected for: {}", fileToWatch.getName());
            lastModified = currentLastModified;
            onFileChanged.accept(fileToWatch);
        }
    }

    public File getFileToWatch() {
        return fileToWatch;
    }
}