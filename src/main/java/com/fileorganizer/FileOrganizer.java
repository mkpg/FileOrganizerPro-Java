package com.fileorganizer;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

/**
 * Core file organization logic.
 * Scans directories and moves files into category-based folders.
 */
public class FileOrganizer {

    private final Path rootPath;
    private final boolean recursive;
    private final List<String> logMessages;
    private int filesOrganized;
    private int foldersCreated;

    public FileOrganizer(Path rootPath, boolean recursive) {
        this.rootPath = rootPath;
        this.recursive = recursive;
        this.logMessages = new ArrayList<>();
        this.filesOrganized = 0;
        this.foldersCreated = 0;
    }

    /**
     * Organizes all files in the root path into category folders.
     * @return OrganizeResult containing stats and log messages
     */
    public OrganizeResult organize() throws IOException {
        logMessages.clear();
        filesOrganized = 0;
        foldersCreated = 0;

        if (!Files.exists(rootPath)) {
            throw new IOException("Path does not exist: " + rootPath);
        }

        if (!Files.isDirectory(rootPath)) {
            throw new IOException("Path is not a directory: " + rootPath);
        }

        log("Starting organization of: " + rootPath);

        if (recursive) {
            organizeRecursive();
        } else {
            organizeTopLevel();
        }

        log("Organization complete! Files organized: " + filesOrganized);
        return new OrganizeResult(filesOrganized, foldersCreated, logMessages);
    }

    private void organizeTopLevel() throws IOException {
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(rootPath)) {
            for (Path file : stream) {
                if (Files.isRegularFile(file)) {
                    organizeFile(file);
                }
            }
        }
    }

    private void organizeRecursive() throws IOException {
        Files.walkFileTree(rootPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                try {
                    // Skip files already in category folders
                    if (!isInCategoryFolder(file)) {
                        organizeFile(file);
                    }
                } catch (IOException e) {
                    log("Error organizing file " + file.getFileName() + ": " + e.getMessage());
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                // Skip category folders to avoid re-processing
                if (isCategoryFolder(dir) && !dir.equals(rootPath)) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void organizeFile(Path file) throws IOException {
        String fileName = file.getFileName().toString();
        String extension = getFileExtension(fileName);
        FileCategory category = FileCategory.fromExtension(extension);

        Path categoryFolder = rootPath.resolve(category.getFolderName());

        // Create category folder if it doesn't exist
        if (!Files.exists(categoryFolder)) {
            Files.createDirectories(categoryFolder);
            foldersCreated++;
            log("Created folder: " + category.getFolderName());
        }

        // Move the file
        Path destination = categoryFolder.resolve(fileName);
        
        // Handle duplicate file names
        destination = getUniqueDestination(destination);

        Files.move(file, destination, StandardCopyOption.REPLACE_EXISTING);
        filesOrganized++;
        log("Moved: " + fileName + " -> " + category.getFolderName() + "/");
    }

    private Path getUniqueDestination(Path destination) {
        if (!Files.exists(destination)) {
            return destination;
        }

        String fileName = destination.getFileName().toString();
        String baseName = fileName;
        String extension = "";

        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            baseName = fileName.substring(0, dotIndex);
            extension = fileName.substring(dotIndex);
        }

        int counter = 1;
        Path parent = destination.getParent();
        while (Files.exists(destination)) {
            String newName = baseName + " (" + counter + ")" + extension;
            destination = parent.resolve(newName);
            counter++;
        }

        return destination;
    }

    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1).toLowerCase();
        }
        return "";
    }

    private boolean isInCategoryFolder(Path file) {
        Path parent = file.getParent();
        return parent != null && isCategoryFolder(parent);
    }

    private boolean isCategoryFolder(Path dir) {
        String dirName = dir.getFileName().toString();
        for (FileCategory category : FileCategory.values()) {
            if (category.getFolderName().equals(dirName)) {
                return true;
            }
        }
        return false;
    }

    private void log(String message) {
        logMessages.add(message);
        System.out.println(message);
    }

    /**
     * Result class containing organization statistics.
     */
    public static class OrganizeResult {
        private final int filesOrganized;
        private final int foldersCreated;
        private final List<String> logMessages;

        public OrganizeResult(int filesOrganized, int foldersCreated, List<String> logMessages) {
            this.filesOrganized = filesOrganized;
            this.foldersCreated = foldersCreated;
            this.logMessages = new ArrayList<>(logMessages);
        }

        public int getFilesOrganized() {
            return filesOrganized;
        }

        public int getFoldersCreated() {
            return foldersCreated;
        }

        public List<String> getLogMessages() {
            return logMessages;
        }
    }
}
