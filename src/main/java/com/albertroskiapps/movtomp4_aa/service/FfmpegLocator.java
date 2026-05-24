package com.albertroskiapps.movtomp4_aa.service;

import java.nio.file.Files;
import java.nio.file.Path;

public class FfmpegLocator {

    public static String getFfmpegPath() {
        return getExecutablePath("ffmpeg.exe");
    }

    public static String getFfprobePath() {
        return getExecutablePath("ffprobe.exe");
    }

    private static String getExecutablePath(String executableName) {
        Path relativePath = Path.of(
                "tools",
                "ffmpeg",
                "bin",
                executableName
        );

        Path foundPath = findExecutable(relativePath);

        if (foundPath == null) {
            throw new IllegalStateException(
                    "Executable not found: " + relativePath.toString()
            );
        }

        return foundPath.toAbsolutePath().toString();
    }

    private static Path findExecutable(Path relativePath) {
        Path pathFromWorkingDirectory = Path.of(System.getProperty("user.dir"))
                .resolve(relativePath);

        if (Files.exists(pathFromWorkingDirectory)) {
            return pathFromWorkingDirectory;
        }

        Path javaHome = Path.of(System.getProperty("java.home"));

        Path appRoot = javaHome.getParent();

        if (appRoot != null) {
            Path pathFromJpackageAppFolder = appRoot
                    .resolve("app")
                    .resolve(relativePath);

            if (Files.exists(pathFromJpackageAppFolder)) {
                return pathFromJpackageAppFolder;
            }

            Path pathFromJpackageRoot = appRoot
                    .resolve(relativePath);

            if (Files.exists(pathFromJpackageRoot)) {
                return pathFromJpackageRoot;
            }
        }

        return null;
    }
}