package com.fileorganizer;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * JavaFX GUI for FileOrganizer Pro.
 * Features a dark theme with organize and scheduler functionality.
 */
public class FileOrganizerGUI extends Application {

    private TextField pathField;
    private CheckBox recursiveCheckBox;
    private ComboBox<Scheduler.Frequency> frequencyCombo;
    private Label statusLabel;
    private TextArea logArea;
    private Scheduler scheduler;
    private Button scheduleButton;

    // Dark theme colors
    private static final String DARK_BG = "#1e1e1e";
    private static final String DARK_SECONDARY = "#2d2d2d";
    private static final String DARK_BORDER = "#3d3d3d";
    private static final String ACCENT_GREEN = "#00c896";
    private static final String ACCENT_BLUE = "#3498db";
    private static final String ACCENT_RED = "#e74c3c";
    private static final String TEXT_PRIMARY = "#ffffff";
    private static final String TEXT_SECONDARY = "#b0b0b0";

    @Override
    public void start(Stage primaryStage) {
        scheduler = new Scheduler();

        // Main container
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: " + DARK_BG + ";");

        // Title
        Label titleLabel = new Label("FileOrganizer Pro");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web(ACCENT_GREEN));
        
        Label subtitleLabel = new Label("Java Edition v2.0.0");
        subtitleLabel.setFont(Font.font("Segoe UI", 12));
        subtitleLabel.setTextFill(Color.web(TEXT_SECONDARY));

        VBox titleBox = new VBox(5, titleLabel, subtitleLabel);
        titleBox.setAlignment(Pos.CENTER);

        // Organize Section
        VBox organizeSection = createOrganizeSection(primaryStage);

        // Scheduler Section
        VBox schedulerSection = createSchedulerSection();

        // Log Area
        VBox logSection = createLogSection();

        // Status Bar
        statusLabel = new Label("Ready");
        statusLabel.setFont(Font.font("Segoe UI", 12));
        statusLabel.setTextFill(Color.web(ACCENT_GREEN));

        root.getChildren().addAll(titleBox, organizeSection, schedulerSection, logSection, statusLabel);

        Scene scene = new Scene(root, 550, 650);
        
        // Apply dark theme CSS
        scene.getRoot().setStyle("-fx-background-color: " + DARK_BG + ";");

        primaryStage.setTitle("FileOrganizer Pro - Java Edition");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Handle window close
        primaryStage.setOnCloseRequest(e -> {
            scheduler.stop();
            Platform.exit();
        });
    }

    private VBox createOrganizeSection(Stage stage) {
        VBox section = createSection("Organize Files");

        // Path selection row
        HBox pathRow = new HBox(10);
        pathRow.setAlignment(Pos.CENTER_LEFT);

        Label pathLabel = new Label("Folder:");
        pathLabel.setTextFill(Color.web(TEXT_PRIMARY));
        pathLabel.setFont(Font.font("Segoe UI", 12));

        pathField = new TextField();
        pathField.setPromptText("Select a folder to organize...");
        pathField.setPrefWidth(320);
        styleTextField(pathField);

        Button browseButton = new Button("Browse...");
        styleButton(browseButton, DARK_SECONDARY);
        browseButton.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Select Folder to Organize");
            File selectedDir = chooser.showDialog(stage);
            if (selectedDir != null) {
                pathField.setText(selectedDir.getAbsolutePath());
            }
        });

        pathRow.getChildren().addAll(pathLabel, pathField, browseButton);

        // Options row
        HBox optionsRow = new HBox(20);
        optionsRow.setAlignment(Pos.CENTER_LEFT);

        recursiveCheckBox = new CheckBox("Include sub-folders (recursive)");
        recursiveCheckBox.setTextFill(Color.web(TEXT_PRIMARY));
        recursiveCheckBox.setFont(Font.font("Segoe UI", 12));

        Button organizeButton = new Button("Organize Now");
        styleButton(organizeButton, ACCENT_GREEN);
        organizeButton.setPrefWidth(140);
        organizeButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        organizeButton.setOnAction(e -> organizeNow());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        optionsRow.getChildren().addAll(recursiveCheckBox, spacer, organizeButton);

        section.getChildren().addAll(pathRow, optionsRow);
        return section;
    }

    private VBox createSchedulerSection() {
        VBox section = createSection("Scheduler");

        // Frequency row
        HBox freqRow = new HBox(15);
        freqRow.setAlignment(Pos.CENTER_LEFT);

        Label freqLabel = new Label("Frequency:");
        freqLabel.setTextFill(Color.web(TEXT_PRIMARY));
        freqLabel.setFont(Font.font("Segoe UI", 12));

        frequencyCombo = new ComboBox<>();
        frequencyCombo.getItems().addAll(Scheduler.Frequency.values());
        frequencyCombo.setValue(Scheduler.Frequency.DAILY);
        frequencyCombo.setStyle("-fx-background-color: " + DARK_SECONDARY + "; -fx-text-fill: " + TEXT_PRIMARY + ";");

        Label infoLabel = new Label("Uses the folder selected above");
        infoLabel.setTextFill(Color.web(TEXT_SECONDARY));
        infoLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));

        freqRow.getChildren().addAll(freqLabel, frequencyCombo, infoLabel);

        // Buttons row
        HBox buttonsRow = new HBox(10);
        buttonsRow.setAlignment(Pos.CENTER_LEFT);

        scheduleButton = new Button("Start Schedule");
        styleButton(scheduleButton, ACCENT_BLUE);
        scheduleButton.setPrefWidth(130);
        scheduleButton.setOnAction(e -> toggleSchedule());

        Button stopButton = new Button("Stop Schedule");
        styleButton(stopButton, ACCENT_RED);
        stopButton.setPrefWidth(130);
        stopButton.setOnAction(e -> stopSchedule());

        Button statusButton = new Button("Check Status");
        styleButton(statusButton, DARK_SECONDARY);
        statusButton.setPrefWidth(120);
        statusButton.setOnAction(e -> checkScheduleStatus());

        buttonsRow.getChildren().addAll(scheduleButton, stopButton, statusButton);

        section.getChildren().addAll(freqRow, buttonsRow);
        return section;
    }

    private VBox createLogSection() {
        VBox section = createSection("Activity Log");

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(150);
        logArea.setWrapText(true);
        logArea.setStyle(
            "-fx-control-inner-background: " + DARK_SECONDARY + ";" +
            "-fx-text-fill: " + TEXT_PRIMARY + ";" +
            "-fx-font-family: 'Consolas';" +
            "-fx-font-size: 11px;"
        );
        logArea.setText("FileOrganizer Pro ready.\nSelect a folder and click 'Organize Now' to start.\n");

        Button clearButton = new Button("Clear Log");
        styleButton(clearButton, DARK_SECONDARY);
        clearButton.setOnAction(e -> logArea.clear());

        section.getChildren().addAll(logArea, clearButton);
        return section;
    }

    private VBox createSection(String title) {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.setStyle(
            "-fx-background-color: " + DARK_SECONDARY + ";" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + DARK_BORDER + ";" +
            "-fx-border-radius: 8;"
        );

        Label sectionTitle = new Label(title);
        sectionTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        sectionTitle.setTextFill(Color.web(ACCENT_GREEN));

        section.getChildren().add(sectionTitle);
        return section;
    }

    private void styleButton(Button button, String bgColor) {
        button.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: derive(" + bgColor + ", 20%);" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        ));
        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        ));
    }

    private void styleTextField(TextField field) {
        field.setStyle(
            "-fx-background-color: " + DARK_BG + ";" +
            "-fx-text-fill: " + TEXT_PRIMARY + ";" +
            "-fx-border-color: " + DARK_BORDER + ";" +
            "-fx-border-radius: 4;" +
            "-fx-background-radius: 4;"
        );
    }

    private void organizeNow() {
        String pathStr = pathField.getText().trim();
        if (pathStr.isEmpty()) {
            setStatus("Please select a folder first!", true);
            return;
        }

        Path path = Paths.get(pathStr);
        boolean recursive = recursiveCheckBox.isSelected();

        try {
            FileOrganizer organizer = new FileOrganizer(path, recursive);
            FileOrganizer.OrganizeResult result = organizer.organize();
            
            // Update log
            StringBuilder logText = new StringBuilder();
            logText.append("--- Organization Complete ---\n");
            logText.append("Files organized: ").append(result.getFilesOrganized()).append("\n");
            logText.append("Folders created: ").append(result.getFoldersCreated()).append("\n\n");
            for (String msg : result.getLogMessages()) {
                logText.append(msg).append("\n");
            }
            logArea.appendText(logText.toString());
            
            setStatus("Done! " + result.getFilesOrganized() + " files organized.", false);
        } catch (IOException e) {
            setStatus("Error: " + e.getMessage(), true);
            logArea.appendText("Error: " + e.getMessage() + "\n");
        }
    }

    private void toggleSchedule() {
        String pathStr = pathField.getText().trim();
        if (pathStr.isEmpty()) {
            setStatus("Please select a folder first!", true);
            return;
        }

        Path path = Paths.get(pathStr);
        boolean recursive = recursiveCheckBox.isSelected();
        Scheduler.Frequency freq = frequencyCombo.getValue();

        scheduler.start(path, recursive, freq, new Scheduler.SchedulerCallback() {
            @Override
            public void onScheduledRun(FileOrganizer.OrganizeResult result) {
                Platform.runLater(() -> {
                    logArea.appendText("[Scheduled] Organized " + result.getFilesOrganized() + " files.\n");
                    setStatus("Scheduled run complete!", false);
                });
            }

            @Override
            public void onError(String error) {
                Platform.runLater(() -> {
                    logArea.appendText("[Scheduler Error] " + error + "\n");
                    setStatus("Scheduler error: " + error, true);
                });
            }
        });

        setStatus("Scheduler started: " + freq.getDisplayName(), false);
        logArea.appendText("Scheduler started: " + freq.getDisplayName() + " for " + path + "\n");
    }

    private void stopSchedule() {
        scheduler.stop();
        setStatus("Scheduler stopped.", false);
        logArea.appendText("Scheduler stopped.\n");
    }

    private void checkScheduleStatus() {
        if (scheduler.isRunning()) {
            String info = "Running: " + scheduler.getFrequency().getDisplayName() + 
                         " | Next run: " + scheduler.getNextRunInfo();
            setStatus(info, false);
            logArea.appendText("Status: " + info + "\n");
        } else {
            setStatus("No schedule is currently active.", false);
            logArea.appendText("Status: No schedule active.\n");
        }
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setTextFill(Color.web(isError ? ACCENT_RED : ACCENT_GREEN));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
