package com.seleniumide.generator;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ScaffoldRunner {
    public static void main(String[] args) throws Exception {
        File out = new File("target/scaffold-demo");
        if (out.exists()) {
            // clean previous
            deleteRecursively(out);
        }
        Map<String, String> tokens = new HashMap<>();
        tokens.put("projectName", "demo-project");
        tokens.put("groupId", "com.example.demo");
        tokens.put("artifactId", "demo-project");
        tokens.put("packageName", "com.example.demo");
        System.out.println("Creating scaffold into: " + out.getAbsolutePath());
        ProjectScaffolder.createProjectFromTemplate("templates/hybrid-template", out, tokens);
        System.out.println("Scaffold created. Listing files:");
        listFiles(out, "");
    }

    private static void listFiles(File dir, String indent) {
        if (!dir.exists()) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File f : children) {
            System.out.println(indent + (f.isDirectory() ? "[D] " : "[F] ") + f.getName());
            if (f.isDirectory()) listFiles(f, indent + "  ");
        }
    }

    private static void deleteRecursively(File f) {
        if (!f.exists()) return;
        if (f.isDirectory()) {
            File[] cs = f.listFiles();
            if (cs != null) for (File c : cs) deleteRecursively(c);
        }
        f.delete();
    }
}
