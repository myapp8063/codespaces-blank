package com.seleniumide.keyword;

import com.seleniumide.model.testcase.Parameter;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.LocatorFactory;
import com.seleniumide.runner.TestContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class DownloadKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(DownloadKeyword.class);

    @Override
    public void execute(TestContext context, TestStep step) {
        WebDriver driver = context.getDriver();
        Optional<Parameter> targetParameter = step.getParameters().stream()
                .filter(p -> "target".equals(p.getId()))
                .findFirst();
        Optional<Parameter> valueParameter = step.getParameters().stream()
                .filter(p -> "value".equals(p.getId()))
                .findFirst();

        if (targetParameter.isPresent() && valueParameter.isPresent()) {
            String locatorString = targetParameter.get().getParameterValue().getValue();
            String downloadPath = valueParameter.get().getParameterValue().getValue();
            try {
                WebElement element = LocatorFactory.findElement(driver, locatorString);
                String fileURL = element.getAttribute("href");

                try (BufferedInputStream in = new BufferedInputStream(new URL(fileURL).openStream());
                     FileOutputStream fileOutputStream = new FileOutputStream(downloadPath)) {
                    byte[] dataBuffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = in.read(dataBuffer, 0, 1024)) != -1) {
                        fileOutputStream.write(dataBuffer, 0, bytesRead);
                    }
                }
                logger.info("Successfully downloaded file to: {}", downloadPath);
            } catch (IOException e) {
                logger.error("Failed to download file from locator: {}", locatorString, e);
            }
        } else {
            logger.error("DownloadKeyword requires 'target' and 'value' parameters.");
        }
    }
}