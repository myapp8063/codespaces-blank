package com.seleniumide.model.pom;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;

public class PageObjectManager {

    public static String readFromFile(File file) throws IOException {
        return Files.readString(file.toPath());
    }

    public static void writeToFile(String content, File file) throws IOException {
        Files.writeString(file.toPath(), content);
    }

    public static void createPageObjectFile(File file, String className, String packageName) throws IOException {
        String content = JavaPageObjectGenerator.generateBoilerplate(className, packageName);
        writeToFile(content, file);
    }

    public static void addElementsToPageObject(File pageObjectFile, List<ElementLocator> locators) throws IOException {
        org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(PageObjectManager.class);
        if (locators == null || locators.isEmpty()) {
            return;
        }

        List<String> lines = Files.readAllLines(pageObjectFile.toPath());
        int insertIndex = -1;
        for (int i = lines.size() - 1; i >= 0; i--) {
            if (lines.get(i).trim().equals("}")) {
                insertIndex = i;
                break;
            }
        }

        if (insertIndex == -1) {
            throw new IOException("Could not find the closing brace of the class to insert new elements.");
        }

        boolean isModified = false;
        for (ElementLocator locator : locators) {
            String validElementName = locator.getName().replaceAll("[^a-zA-Z0-9_]", "_");
            String findByAnnotation = String.format("@FindBy(%s = \"%s\")", locator.getType(), locator.getValue());
            String fieldDeclaration = String.format("private WebElement %s;", validElementName);

            boolean nameExists = lines.stream().anyMatch(line -> line.trim().contains(fieldDeclaration));
            boolean valueExists = lines.stream().anyMatch(line -> line.trim().contains(findByAnnotation));

            if (nameExists) {
                logger.warn("Element with name '{}' already exists in {}. Skipping.", validElementName, pageObjectFile.getName());
                continue;
            }
            if (valueExists) {
                logger.warn("Element with locator '{}' already exists in {}. Skipping.", findByAnnotation, pageObjectFile.getName());
                continue;
            }

            lines.add(insertIndex, String.format("\n    %s\n    %s\n", findByAnnotation, fieldDeclaration));
            isModified = true;
        }

        if (isModified) {
            writeToFile(String.join("\n", lines), pageObjectFile);
            logger.info("Added new locators to {}", pageObjectFile.getName());
        }
    }

    public static void addElementToPageObject(File pageObjectFile, ElementLocator locator) throws IOException {
        // This method now serves as a convenience wrapper for adding a single element.
        addElementsToPageObject(pageObjectFile, Collections.singletonList(locator));
    }

    public static PageObject loadPageObject(File file) throws IOException {
        List<String> lines = Files.readAllLines(file.toPath());
        PageObject po = new PageObject();

        // Extract class name
        for (String line : lines) {
            if (line.contains("public class")) {
                String[] parts = line.split(" ");
                for (int i = 0; i < parts.length; i++) {
                    if ("class".equals(parts[i].trim()) && (i + 1) < parts.length) {
                        po.setPageName(parts[i + 1].replace("{", "").trim());
                        break;
                    }
                }
            }
        }

        // Extract locators
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.startsWith("@FindBy")) {
                try {
                    String findByContent = line.substring(line.indexOf('(') + 1, line.lastIndexOf(')'));
                    String[] parts = findByContent.split("=");
                    String type = parts[0].trim();
                    String value = parts[1].trim().replaceAll("\"", "");

                    String nextLine = lines.get(i + 1).trim();
                    String[] nameParts = nextLine.split(" ");
                    String name = nameParts[nameParts.length - 1].replace(";", "");

                    po.getLocators().add(new ElementLocator(name, type, value));
                    i++; // skip next line
                } catch (Exception e) {
                    // ignore, parsing failed for this line
                }
            }
        }
        return po;
    }
}