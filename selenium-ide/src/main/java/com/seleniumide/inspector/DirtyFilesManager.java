package com.seleniumide.inspector;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class DirtyFilesManager {

    private static DirtyFilesManager instance;
    private final Set<String> dirtyFiles = new HashSet<>();

    private DirtyFilesManager() {}

    public static synchronized DirtyFilesManager getInstance() {
        if (instance == null) {
            instance = new DirtyFilesManager();
        }
        return instance;
    }

    public void markAsDirty(File file) {
        if (file != null) {
            dirtyFiles.add(file.getAbsolutePath());
        }
    }

    public void markAsClean(File file) {
        if (file != null) {
            dirtyFiles.remove(file.getAbsolutePath());
        }
    }

    public boolean isDirty(File file) {
        return file != null && dirtyFiles.contains(file.getAbsolutePath());
    }

    public Set<String> getDirtyFiles() {
        return new HashSet<>(dirtyFiles);
    }

    public void clear() {
        dirtyFiles.clear();
    }
}