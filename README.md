# FileOrganizer Pro - Java Edition

A Java-based file organizer with a modern dark-themed GUI and built-in scheduler functionality.

## Features

- **Automatic File Sorting**: Organizes files by extension into category folders
  - Images (jpg, png, gif, bmp, svg, webp...)
  - Documents (pdf, doc, docx, txt, xlsx, ppt...)
  - Videos (mp4, mov, avi, mkv, wmv...)
  - Archives (zip, rar, 7z, tar, gz...)
  - Audio (mp3, wav, flac, aac, ogg...)
  - Code (java, py, js, html, css, cpp...)
  - Others (everything else)
  
- **Dark-Themed JavaFX GUI**: Modern, sleek interface
- **Recursive Mode**: Process all sub-folders
- **Built-in Scheduler**: Hourly, Daily, or Weekly automatic organization
- **Duplicate Handling**: Automatically renames duplicate files
- **Activity Log**: See exactly what was organized

## Requirements

- Java 17 or higher
- Maven 3.6+

## Build & Run

### Option 1: Using Maven (Recommended)

```bash
# Navigate to project directory
cd FileOrganizerPro-Java

# Compile and run
mvn clean javafx:run
```

### Option 2: Build JAR

```bash
# Build the JAR
mvn clean package

# Run the JAR
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -jar target/FileOrganizerPro-2.0.0.jar
```

### Option 3: Using IDE

1. Open the project in IntelliJ IDEA or Eclipse
2. Import as Maven project
3. Run `Main.java`

## Project Structure

```
FileOrganizerPro-Java/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
└── src/
    └── main/
        └── java/
            └── com/
                └── fileorganizer/
                    ├── Main.java            # Entry point
                    ├── FileOrganizerGUI.java # JavaFX GUI
                    ├── FileOrganizer.java   # Core logic
                    ├── FileCategory.java    # Category enum
                    └── Scheduler.java       # Timer-based scheduler
```

## Usage

### GUI Mode
1. Launch the application
2. Click "Browse..." to select a folder
3. Check "Include sub-folders" if needed
4. Click "Organize Now"

### Scheduler
1. Select a folder
2. Choose frequency (Hourly/Daily/Weekly)
3. Click "Start Schedule"
4. The app will organize the folder automatically

## Tech Stack

- **Java 17**
- **JavaFX 21** (GUI)
- **Maven** (Build tool)
- **java.nio.file** (File operations)
- **java.util.Timer** (Scheduling)

## Key Skills Demonstrated

- Object-Oriented Programming (OOP)
- JavaFX GUI Development
- File I/O with NIO.2
- Enums and Collections
- Design Patterns (Observer/Callback)
- Maven Build Configuration
- Multi-threading (Timer)

## License

MIT License

## Author

ManiKanda Prabu V K
