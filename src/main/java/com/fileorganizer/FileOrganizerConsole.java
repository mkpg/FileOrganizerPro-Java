package com.fileorganizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * Console-based interface for FileOrganizer Pro.
 * Works without JavaFX - pure command line.
 */
public class FileOrganizerConsole {

    private static final String BANNER = """
    ╔═══════════════════════════════════════════════════════════╗
    ║           FileOrganizer Pro - Java Edition                ║
    ║                    Console Version                        ║
    ╚═══════════════════════════════════════════════════════════╝
    """;

    private static final String MENU = """
    
    ┌─────────────────────────────────────┐
    │  1. Organize a folder               │
    │  2. Organize with sub-folders       │
    │  3. View supported categories       │
    │  4. Exit                            │
    └─────────────────────────────────────┘
    """;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println(BANNER);
        
        boolean running = true;
        while (running) {
            System.out.println(MENU);
            System.out.print("  Choose an option (1-4): ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1" -> organizeFolder(scanner, false);
                case "2" -> organizeFolder(scanner, true);
                case "3" -> showCategories();
                case "4" -> {
                    System.out.println("\n  Goodbye! 👋\n");
                    running = false;
                }
                default -> System.out.println("\n  ⚠ Invalid option. Please choose 1-4.\n");
            }
        }
        
        scanner.close();
    }

    private static void organizeFolder(Scanner scanner, boolean recursive) {
        System.out.println("\n  ┌─────────────────────────────────────┐");
        System.out.println("  │  " + (recursive ? "Recursive" : "Single Folder") + " Organization          │");
        System.out.println("  └─────────────────────────────────────┘");
        
        System.out.print("\n  Enter folder path: ");
        String pathStr = scanner.nextLine().trim();
        
        // Remove quotes if present
        if (pathStr.startsWith("\"") && pathStr.endsWith("\"")) {
            pathStr = pathStr.substring(1, pathStr.length() - 1);
        }
        
        Path path = Paths.get(pathStr);
        
        if (!Files.exists(path)) {
            System.out.println("\n  ❌ Error: Path does not exist!");
            return;
        }
        
        if (!Files.isDirectory(path)) {
            System.out.println("\n  ❌ Error: Path is not a directory!");
            return;
        }
        
        System.out.println("\n  ⏳ Organizing files...\n");
        
        try {
            FileOrganizer organizer = new FileOrganizer(path, recursive);
            FileOrganizer.OrganizeResult result = organizer.organize();
            
            System.out.println("\n  ╔═══════════════════════════════════════╗");
            System.out.println("  ║           ORGANIZATION COMPLETE       ║");
            System.out.println("  ╠═══════════════════════════════════════╣");
            System.out.printf("  ║  Files organized:  %-18d ║%n", result.getFilesOrganized());
            System.out.printf("  ║  Folders created:  %-18d ║%n", result.getFoldersCreated());
            System.out.println("  ╚═══════════════════════════════════════╝");
            
        } catch (IOException e) {
            System.out.println("\n  ❌ Error: " + e.getMessage());
        }
    }

    private static void showCategories() {
        System.out.println("\n  ┌─────────────────────────────────────────────────────────┐");
        System.out.println("  │              SUPPORTED FILE CATEGORIES                  │");
        System.out.println("  ├─────────────────────────────────────────────────────────┤");
        
        for (FileCategory category : FileCategory.values()) {
            String extensions = String.join(", ", category.getExtensions());
            if (extensions.length() > 40) {
                extensions = extensions.substring(0, 37) + "...";
            }
            System.out.printf("  │  %-10s │ %-42s │%n", category.getFolderName(), extensions);
        }
        
        System.out.println("  └─────────────────────────────────────────────────────────┘");
    }
}
