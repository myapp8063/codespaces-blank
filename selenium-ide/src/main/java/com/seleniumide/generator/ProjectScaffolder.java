package com.seleniumide.generator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Enumeration;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * ProjectScaffolder: extracts embedded templates and performs simple token substitution.
 */
public class ProjectScaffolder {
        private static final Logger logger = LoggerFactory.getLogger(ProjectScaffolder.class);

        public static void createProjectStructure(File baseDir, ProjectOptions opts) throws IOException {
                if (baseDir == null) throw new IllegalArgumentException("baseDir is required");
                if (!baseDir.exists()) baseDir.mkdirs();
                File src = new File(baseDir, "src/main/java");
                src.mkdirs();
                writeStringToFile(new File(baseDir, "README.md"), "# Generated project\n");
                logger.info("Project scaffold created at {}", baseDir.getAbsolutePath());
        }

        public static void createProjectFromTemplate(String templatePath, File targetDir, Map<String, String> tokens) throws IOException {
                if (templatePath == null || templatePath.isEmpty()) throw new IllegalArgumentException("templatePath is required");
                if (targetDir == null) throw new IllegalArgumentException("targetDir is required");
                if (!targetDir.exists()) Files.createDirectories(targetDir.toPath());
                        ClassLoader cl = Thread.currentThread().getContextClassLoader();
                        URL url = cl.getResource(templatePath);
                        logger.info("Scaffolding template '{}' -> {} (tokens={})", templatePath, targetDir.getAbsolutePath(), tokens == null ? 0 : tokens.size());
                        if (url != null) {
                                String protocol = url.getProtocol();
                                logger.debug("Template resource URL: {} protocol: {}", url, protocol);
                                if ("file".equals(protocol)) {
                                        // resources on filesystem (e.g., running from IDE)
                                        Path src = new File(url.getPath()).toPath();
                                        logger.debug("Copying template from filesystem path: {}", src);
                                        copyDirectoryWithSubstitution(src, targetDir.toPath(), tokens);
                                        return;
                                } else if ("jar".equals(protocol)) {
                                        // packaged inside jar
                                        JarURLConnection jconn = (JarURLConnection) url.openConnection();
                                        try (JarFile jf = jconn.getJarFile()) {
                                                String prefix = jconn.getEntryName();
                                                logger.debug("Jar entry prefix: {}", prefix);
                                                Enumeration<JarEntry> entries = jf.entries();
                                                while (entries.hasMoreElements()) {
                                                        JarEntry e = entries.nextElement();
                                                        String name = e.getName();
                                                        // match entries that contain the template path to be robust to different jar layouts
                                                        int idx = name.indexOf(templatePath);
                                                        if (idx < 0) continue;
                                                        String relative = name.substring(idx + templatePath.length());
                                                        if (relative.startsWith("/")) relative = relative.substring(1);
                                                        File dest = new File(targetDir, relative);
                                                        if (e.isDirectory()) {
                                                                logger.debug("Creating dir from template: {}", dest.getAbsolutePath());
                                                                dest.mkdirs();
                                                        } else {
                                                                dest.getParentFile().mkdirs();
                                                                try (InputStream is = jf.getInputStream(e)) {
                                                                        logger.debug("Copying file from template: {} -> {}", name, dest.getAbsolutePath());
                                                                        writeStreamWithOptionalSubstitution(is, dest.toPath(), tokens, name);
                                                                }
                                                        }
                                                }
                                                return;
                                        }
                                }
                        }

                // fallback to direct filesystem
                File fs = new File(templatePath);
                if (fs.exists() && fs.isDirectory()) {
                        copyDirectoryWithSubstitution(fs.toPath(), targetDir.toPath(), tokens);
                        return;
                }

                throw new IOException("Template not found: " + templatePath);
        }

        private static void copyDirectoryWithSubstitution(Path src, Path dest, Map<String, String> tokens) throws IOException {
                Files.walkFileTree(src, new SimpleFileVisitor<Path>() {
                        @Override
                        public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                                Path rel = src.relativize(dir);
                                Path target = dest.resolve(rel.toString());
                                Files.createDirectories(target);
                                return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                                Path rel = src.relativize(file);
                                Path target = dest.resolve(rel.toString());
                                Files.createDirectories(target.getParent());
                                try (InputStream is = Files.newInputStream(file)) {
                                        writeStreamWithOptionalSubstitution(is, target, tokens, file.getFileName().toString());
                                }
                                return FileVisitResult.CONTINUE;
                        }
                });
        }

        private static void writeStreamWithOptionalSubstitution(InputStream is, Path dest, Map<String, String> tokens, String name) throws IOException {
                String lower = name.toLowerCase();
                boolean treatAsText = lower.endsWith(".java") || lower.endsWith(".xml") || lower.endsWith(".md") || lower.endsWith(".properties") || lower.endsWith("pom.xml") || lower.endsWith(".txt") || lower.endsWith(".yml") || lower.endsWith(".yaml") || lower.endsWith(".project");
                if (treatAsText && tokens != null && !tokens.isEmpty()) {
                        try (BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                                StringBuilder sb = new StringBuilder();
                                String line;
                                while ((line = r.readLine()) != null) {
                                        for (Map.Entry<String, String> e : tokens.entrySet()) {
                                                line = line.replace("${" + e.getKey() + "}", e.getValue());
                                        }
                                        sb.append(line).append(System.lineSeparator());
                                }
                                Files.writeString(dest, sb.toString(), StandardCharsets.UTF_8);
                                return;
                        }
                }
                Files.copy(is, dest, StandardCopyOption.REPLACE_EXISTING);
        }

        private static void writeStringToFile(File f, String content) throws IOException {
                Files.createDirectories(f.getParentFile().toPath());
                Files.writeString(f.toPath(), content, StandardCharsets.UTF_8);
        }
}
