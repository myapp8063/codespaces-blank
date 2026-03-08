package com.seleniumide.model.pom;



public class JavaPageObjectGenerator {
    public static String generateBoilerplate(String className, String packageName) {
        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(packageName).append(";\n\n");
        sb.append("import org.openqa.selenium.WebDriver;\n");
        sb.append("import org.openqa.selenium.WebElement;\n");
        sb.append("import org.openqa.selenium.support.FindBy;\n");
        sb.append("import org.openqa.selenium.support.PageFactory;\n\n");
        sb.append("public class ").append(className).append(" {\n\n");
        sb.append("    private WebDriver driver;\n\n");
        sb.append("    public ").append(className).append("(WebDriver driver) {\n");
        sb.append("        this.driver = driver;\n");
        sb.append("        PageFactory.initElements(driver, this);\n");
        sb.append("    }\n\n");
        sb.append("}\n");
        return sb.toString();
    }

    /**
     * Convert element name to Java class name (PascalCase)
     */
    public static String convertToClassName(String name) {
        String[] parts = name.split("[^a-zA-Z0-9]");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                sb.append(capitalize(part));
            }
        }
        String result = sb.toString();
        return result.isEmpty() ? "PageObject" : result;
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? "" : s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
