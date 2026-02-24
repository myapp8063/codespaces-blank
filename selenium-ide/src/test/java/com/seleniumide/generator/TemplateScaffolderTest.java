package com.seleniumide.generator;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TemplateScaffolderTest {

    @Test
    public void extractEmbeddedTemplate_andBuild() throws Exception {
        Path tmp = Files.createTempDirectory("scaffold-test-");
        File target = tmp.toFile();

        Map<String, String> tokens = new HashMap<>();
        tokens.put("packageName", "com.example.generated");
        tokens.put("projectName", "generated-sample");
        tokens.put("groupId", "com.example.generated");
        tokens.put("artifactId", "generated-sample");

        // Template path relative to resources
        ProjectScaffolder.createProjectFromTemplate("templates/hybrid-template", target, tokens);

        File pom = new File(target, "pom.xml");
        File readme = new File(target, "README.md");
        File loginPage = new File(target, "src/main/java/com/example/pages/LoginPage.java");

        assertTrue(pom.exists(), "pom.xml should exist in generated project");
        assertTrue(readme.exists(), "README.md should exist in generated project");
        assertTrue(loginPage.exists(), "LoginPage.java should be copied into generated project");

        // Try a quick mvn package (skip tests) to ensure the generated POM at least packages.
        ProcessBuilder pb = new ProcessBuilder("mvn", "-f", pom.getAbsolutePath(), "-DskipTests=true", "package");
        pb.directory(target);
        pb.inheritIO();
        Process p = pb.start();
        int exit = p.waitFor();
        assertEquals(0, exit, "Maven package should exit with code 0");
    }
}
