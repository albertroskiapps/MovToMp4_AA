package com.albertroskiapps.movtomp4_aa;

import com.albertroskiapps.movtomp4_aa.service.FfmpegService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.kordamp.bootstrapfx.BootstrapFX;
//import org.kordamp.ikonli.javafx.FontIcon;

import java.awt.Desktop;
import java.io.File;

public class MovToMp4App extends Application {

    private File selectedVideo;

    private Button selectVideoButton;

    private Button convertButton;

    private final Label selectedFileLabel = new Label("No video selected");
    private final Label statusLabel = new Label("Ready.");
    private final Label progressLabel = new Label("Progress: 0%");

    private final ProgressBar progressBar = new ProgressBar(0);
    private final TextArea logArea = new TextArea();

    private final FfmpegService ffmpegService = new FfmpegService();

    @Override
    public void start(Stage stage) {
        stage.setTitle("MovToMp4 AA");

        Label titleLabel = new Label("MovToMp4 AA");
        titleLabel.getStyleClass().addAll("h2");

        selectVideoButton = new Button("Select video");
        //selectVideoButton.setGraphic(new FontIcon("fas-folder-open"));
        selectVideoButton.getStyleClass().addAll("btn", "btn-primary");

        convertButton = new Button("Convert to MP4");
        //convertButton.setGraphic(new FontIcon("fas-file-video"));
        convertButton.getStyleClass().addAll("btn", "btn-success");

        progressBar.setPrefWidth(Double.MAX_VALUE);
        progressBar.setProgress(0);

        logArea.setEditable(false);
        logArea.setPrefHeight(230);

        Label footerLabel = new Label("Developed by ALBERTROSKIAPPS · FFmpeg used as conversion engine");
        footerLabel.getStyleClass().addAll("text-muted");
        footerLabel.setStyle("-fx-font-size: 12px;");

        selectVideoButton.setOnAction(event -> selectVideo(stage));
        convertButton.setOnAction(event -> convertVideo());

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(
                titleLabel,
                selectedFileLabel,

                selectVideoButton,
                convertButton,

                statusLabel,
                progressLabel,
                progressBar,

                new Label("Log:"),
                logArea,
                footerLabel
        );

        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());

        stage.setMinWidth(1280);
        stage.setMinHeight(720);

        stage.setScene(scene);
        stage.show();
    }

    private void selectVideo(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select iPhone video");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Video files",
                        "*.mov",
                        "*.mp4",
                        "*.m4v"
                )
        );

        selectedVideo = fileChooser.showOpenDialog(stage);

        if (selectedVideo != null) {
            selectedFileLabel.setText(selectedVideo.getAbsolutePath());
            statusLabel.setText("Video selected.");
            resetProgress();
            log("Selected video: " + selectedVideo.getName());
        }
    }


    private void convertVideo() {
        if (selectedVideo == null) {
            log("Error: select a video first.");
            statusLabel.setText("Error: no video selected.");
            return;
        }

        File outputFile = createAvailableOutputFile(selectedVideo);

        resetProgress();
        setConverting(true);

        log("Starting conversion...");
        log("Output file: " + outputFile.getAbsolutePath());

        ffmpegService.convertToMp4(
                selectedVideo,
                outputFile,
                this::log,
                this::updateProgress,
                () -> openOutputFolder(outputFile),
                () -> setConverting(false)
        );
    }

    private File createAvailableOutputFile(File inputFile) {
        File parentFolder = inputFile.getParentFile();
        String baseName = removeExtension(inputFile.getName());

        File outputFile = new File(
                parentFolder,
                baseName + "_converted.mp4"
        );

        int counter = 1;

        while (outputFile.exists()) {
            outputFile = new File(
                    parentFolder,
                    baseName + "_converted_" + counter + ".mp4"
            );

            counter++;
        }

        return outputFile;
    }

    private void updateProgress(double progress) {
        progressBar.setProgress(progress);

        int percentage = (int) Math.round(progress * 100);

        progressLabel.setText("Progress: " + percentage + "%");
        statusLabel.setText("Converting... " + percentage + "%");
    }

    private void resetProgress() {
        progressBar.setProgress(0);
        progressLabel.setText("Progress: 0%");
    }

    private void setConverting(boolean converting) {
        selectVideoButton.setDisable(converting);
        convertButton.setDisable(converting);

        if (converting) {
            statusLabel.setText("Converting...");
        } else {
            statusLabel.setText("Ready.");
        }
    }

    private void openOutputFolder(File outputFile) {
        File outputFolder = outputFile.getParentFile();

        if (outputFolder == null || !outputFolder.exists()) {
            log("Error: output folder not found.");
            return;
        }

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(outputFolder);
                log("Output folder opened.");
            } else {
                log("Error: opening folders is not supported on this system.");
            }

        } catch (Exception e) {
            log("Error opening output folder: " + e.getMessage());
        }
    }

    private String removeExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf(".");

        if (dotIndex == -1) {
            return fileName;
        }

        return fileName.substring(0, dotIndex);
    }

    private void log(String message) {
        logArea.appendText(message + "\n");
    }

    public static void main(String[] args) {
        launch(args);
    }
}