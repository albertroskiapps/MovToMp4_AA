package com.albertroskiapps.movtomp4_aa.service;

import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.List;
import java.util.function.Consumer;

public class FfmpegService {

    public void testFfmpeg(Consumer<String> logger) {
        Thread thread = new Thread(() -> {
            try {
                List<String> command = List.of(
                        FfmpegLocator.getFfmpegPath(),
                        "-version"
                );

                runSimpleCommand(
                        command,
                        logger,
                        "FFmpeg detected correctly.",
                        null,
                        null
                );

            } catch (Exception e) {
                sendLog(logger, "Error locating FFmpeg: " + e.getMessage());
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    public void convertToMp4(
            File inputFile,
            File outputFile,
            Consumer<String> logger,
            Consumer<Double> progressUpdater,
            Runnable onSuccess,
            Runnable onFinish
    ) {
        Thread thread = new Thread(() -> {
            try {
                sendLog(logger, "Using FFmpeg from: " + FfmpegLocator.getFfmpegPath());
                sendLog(logger, "Using FFprobe from: " + FfmpegLocator.getFfprobePath());

                sendLog(logger, "Reading video duration with ffprobe...");

                double durationSeconds = getVideoDurationInSeconds(inputFile, logger);

                if (durationSeconds <= 0) {
                    sendLog(logger, "Error: could not read video duration.");
                    runOnFxThread(onFinish);
                    return;
                }

                sendLog(logger, "Video duration: " + formatDecimal(durationSeconds) + " seconds.");

                List<String> command = List.of(
                        FfmpegLocator.getFfmpegPath(),

                        "-y",
                        "-hide_banner",
                        "-nostats",
                        "-stats_period", "0.5",
                        "-progress", "pipe:1",

                        "-i", inputFile.getAbsolutePath(),

                        "-c:v", "libx264",
                        "-preset", "medium",
                        "-crf", "20",
                        "-pix_fmt", "yuv420p",

                        "-c:a", "aac",
                        "-b:a", "160k",

                        "-movflags", "+faststart",
                        outputFile.getAbsolutePath()
                );

                runFfmpegWithProgress(
                        command,
                        logger,
                        progressUpdater,
                        durationSeconds,
                        "Conversion completed successfully.",
                        onSuccess,
                        onFinish
                );

            } catch (Exception e) {
                sendLog(logger, "Error: " + e.getMessage());
                runOnFxThread(onFinish);
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private double getVideoDurationInSeconds(File inputFile, Consumer<String> logger) {
        List<String> command = List.of(
                FfmpegLocator.getFfprobePath(),
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=noprint_wrappers=1:nokey=1",
                inputFile.getAbsolutePath()
        );

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            )) {
                String line;

                while ((line = reader.readLine()) != null) {
                    output.append(line.trim());
                }
            }

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                sendLog(logger, "ffprobe finished with error code: " + exitCode);
                return -1;
            }

            return Double.parseDouble(output.toString());

        } catch (Exception e) {
            sendLog(logger, "Error running ffprobe: " + e.getMessage());
            return -1;
        }
    }

    private void runFfmpegWithProgress(
            List<String> command,
            Consumer<String> logger,
            Consumer<Double> progressUpdater,
            double durationSeconds,
            String successMessage,
            Runnable onSuccess,
            Runnable onFinish
    ) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            )) {
                String line;

                while ((line = reader.readLine()) != null) {
                    processProgressLine(line, logger, progressUpdater, durationSeconds);
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                updateProgress(progressUpdater, 1.0);
                sendLog(logger, successMessage);
                runOnFxThread(onSuccess);

            } else {
                sendLog(logger, "Process finished with error code: " + exitCode);
            }

        } catch (Exception e) {
            sendLog(logger, "Error running FFmpeg: " + e.getMessage());

        } finally {
            runOnFxThread(onFinish);
        }
    }

    private void processProgressLine(
            String line,
            Consumer<String> logger,
            Consumer<Double> progressUpdater,
            double durationSeconds
    ) {
        if (line.startsWith("out_time=")) {
            String timeText = line.substring("out_time=".length()).trim();
            double currentSeconds = parseFfmpegTimeToSeconds(timeText);

            if (currentSeconds >= 0 && durationSeconds > 0) {
                double progress = currentSeconds / durationSeconds;

                if (progress > 1.0) {
                    progress = 1.0;
                }

                updateProgress(progressUpdater, progress);
            }

            return;
        }

        if (line.startsWith("out_time_ms=")) {
            String timeText = line.substring("out_time_ms=".length()).trim();

            try {
                double currentSeconds = Double.parseDouble(timeText) / 1_000_000.0;
                double progress = currentSeconds / durationSeconds;

                if (progress > 1.0) {
                    progress = 1.0;
                }

                updateProgress(progressUpdater, progress);

            } catch (NumberFormatException ignored) {
                // Ignore invalid progress line.
            }

            return;
        }

        if (line.startsWith("progress=")) {
            return;
        }

        if (!line.isBlank()) {
            sendLog(logger, line);
        }
    }

    private double parseFfmpegTimeToSeconds(String timeText) {
        try {
            String[] parts = timeText.split(":");

            if (parts.length != 3) {
                return -1;
            }

            double hours = Double.parseDouble(parts[0]);
            double minutes = Double.parseDouble(parts[1]);
            double seconds = Double.parseDouble(parts[2]);

            return (hours * 3600) + (minutes * 60) + seconds;

        } catch (Exception e) {
            return -1;
        }
    }

    private void runSimpleCommand(
            List<String> command,
            Consumer<String> logger,
            String successMessage,
            Runnable onSuccess,
            Runnable onFinish
    ) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            )) {
                String line;

                while ((line = reader.readLine()) != null) {
                    sendLog(logger, line);
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                sendLog(logger, successMessage);
                runOnFxThread(onSuccess);
            } else {
                sendLog(logger, "Process finished with error code: " + exitCode);
            }

        } catch (Exception e) {
            sendLog(logger, "Error: " + e.getMessage());

        } finally {
            runOnFxThread(onFinish);
        }
    }

    private void updateProgress(Consumer<Double> progressUpdater, double progress) {
        if (progressUpdater != null) {
            Platform.runLater(() -> progressUpdater.accept(progress));
        }
    }

    private void sendLog(Consumer<String> logger, String message) {
        if (logger != null) {
            Platform.runLater(() -> logger.accept(message));
        }
    }

    private void runOnFxThread(Runnable runnable) {
        if (runnable != null) {
            Platform.runLater(runnable);
        }
    }

    private String formatDecimal(double number) {
        return String.format("%.2f", number);
    }
}