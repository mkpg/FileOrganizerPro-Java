package com.fileorganizer;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Enum representing file categories with their associated extensions.
 */
public enum FileCategory {
    IMAGES("Images", "jpg", "jpeg", "png", "gif", "bmp", "tiff", "svg", "webp", "ico"),
    DOCUMENTS("Documents", "pdf", "doc", "docx", "txt", "xlsx", "xls", "ppt", "pptx", "odt", "rtf", "csv"),
    VIDEOS("Videos", "mp4", "mov", "avi", "mkv", "wmv", "flv", "webm", "m4v"),
    ARCHIVES("Archives", "zip", "rar", "7z", "tar", "gz", "bz2", "xz"),
    AUDIO("Audio", "mp3", "wav", "flac", "aac", "ogg", "wma", "m4a"),
    CODE("Code", "java", "py", "js", "html", "css", "cpp", "c", "h", "json", "xml", "sql"),
    OTHERS("Others");

    private final String folderName;
    private final Set<String> extensions;

    FileCategory(String folderName, String... extensions) {
        this.folderName = folderName;
        this.extensions = new HashSet<>(Arrays.asList(extensions));
    }

    public String getFolderName() {
        return folderName;
    }

    public Set<String> getExtensions() {
        return extensions;
    }

    /**
     * Determines the category for a given file extension.
     * @param extension The file extension (without the dot)
     * @return The matching FileCategory, or OTHERS if no match
     */
    public static FileCategory fromExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return OTHERS;
        }
        String ext = extension.toLowerCase().replace(".", "");
        for (FileCategory category : values()) {
            if (category.getExtensions().contains(ext)) {
                return category;
            }
        }
        return OTHERS;
    }
}
