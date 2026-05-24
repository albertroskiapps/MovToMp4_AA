# MovToMp4 AA

**MovToMp4 AA** is a lightweight Windows desktop application developed by **ALBERTROSKIAPPS** for converting iPhone `.MOV` video files into `.MP4` format.

The application provides a simple graphical interface to select a video, convert it, track the conversion progress in real time, avoid overwriting existing output files, and automatically open the output folder when the conversion is completed.

---

## Features

- Convert iPhone `.MOV` videos to `.MP4`
- Also accepts common video extensions such as `.mp4` and `.m4v`
- Real-time conversion progress bar
- Automatic output folder opening after successful conversion
- Prevents overwriting existing converted files
    - Example:
        - `video_converted.mp4`
        - `video_converted_1.mp4`
        - `video_converted_2.mp4`
- Uses local FFmpeg and FFprobe binaries bundled with the application
- Does not require FFmpeg to be installed in the Windows PATH when using the portable release
- Portable Windows build generated with `jpackage`

---

## Technologies Used

- **Java**
- **JavaFX**
- **Maven**
- **BootstrapFX**
- **FFmpeg**
- **FFprobe**
- **jpackage**
- **Git / GitHub**

---

## How It Works

The application uses **JavaFX** for the desktop graphical interface.

Video conversion is handled by **FFmpeg**, executed locally from Java using `ProcessBuilder`.

The application also uses **FFprobe** to read the input video's duration. This duration is used to calculate and display real-time conversion progress while FFmpeg processes the file.

Basic workflow:

```txt
Select video
    ↓
Read duration with FFprobe
    ↓
Convert video with FFmpeg
    ↓
Update progress bar
    ↓
Save MP4 output file
    ↓
Open output folder
```

---

## Output File Naming

Converted videos are saved in the same folder as the original video.

Example:

```txt
Input:
IMG_1234.MOV

Output:
IMG_1234_converted.mp4
```

If the output file already exists, the application automatically creates a new available filename:

```txt
IMG_1234_converted.mp4
IMG_1234_converted_1.mp4
IMG_1234_converted_2.mp4
IMG_1234_converted_3.mp4
```

This prevents accidental overwriting of previous conversions.

---

## FFmpeg Information

This application uses **FFmpeg** as an external video conversion engine.

FFmpeg is **not developed by ALBERTROSKIAPPS**. FFmpeg is a separate open-source multimedia project.

Official FFmpeg website:

```txt
https://ffmpeg.org/
```

Official FFmpeg source code:

```txt
https://github.com/FFmpeg/FFmpeg
```

The FFmpeg Windows build used during development was downloaded from:

```txt
https://github.com/BtbN/FFmpeg-Builds/releases
```

The portable Windows release of this application may include:

```txt
ffmpeg.exe
ffprobe.exe
ffplay.exe
FFmpeg DLL files
FFmpeg license text
FFmpeg notice file
```

---

## FFmpeg Build Used

During development, this project used a Windows build from **BtbN/FFmpeg-Builds**.

BtbN provides different FFmpeg build variants, including:

```txt
gpl
lgpl
gpl-shared
lgpl-shared
nonfree
```

The current project was tested with a GPL/shared-style Windows build that includes FFmpeg executables and shared DLL files.

Because this project uses a GPL FFmpeg build, the FFmpeg binaries included in the portable release should be treated as distributed under the **GNU General Public License**.

---

## FFmpeg License Notice

FFmpeg has its own license terms.

FFmpeg is generally licensed under the **GNU Lesser General Public License (LGPL)**, but some optional components are licensed under the **GNU General Public License (GPL)**. If a build includes GPL components, the resulting FFmpeg build is GPL.

The included FFmpeg binaries are distributed separately from the application code and are used as external executable tools.

This repository includes a dedicated FFmpeg notice file:

```txt
tools/ffmpeg/README-FFMPEG.txt
```

The FFmpeg license text should also be included with any distributed build:

```txt
tools/ffmpeg/LICENSE.txt
```

Do not remove or modify the FFmpeg license text.

---

## Development FFmpeg Folder Structure

For local development, place FFmpeg inside the project using this structure:

```txt
tools/
└── ffmpeg/
    ├── README-FFMPEG.txt
    ├── LICENSE.txt
    └── bin/
        ├── ffmpeg.exe
        ├── ffprobe.exe
        ├── ffplay.exe
        ├── avcodec-*.dll
        ├── avdevice-*.dll
        ├── avfilter-*.dll
        ├── avformat-*.dll
        ├── avutil-*.dll
        ├── swresample-*.dll
        └── swscale-*.dll
```

The `bin` folder is ignored by Git in this repository to avoid storing large binary files directly in the source repository.

---

## Why FFmpeg Binaries Are Not Stored Directly in the Repository

The source repository is intended to contain the application source code and documentation.

Generated builds, executables, DLL files and portable ZIP files are not stored directly in Git.

Instead, the recommended distribution method is:

```txt
Source code → GitHub repository
Portable Windows ZIP → GitHub Releases
```

This keeps the repository clean while still allowing users to download a ready-to-use version of the app.

---

## Portable Windows Release

The portable release is generated using `jpackage`.

The portable ZIP should contain the full application folder, not only the `.exe` file.

Example:

```txt
MovToMp4 AA/
├── MovToMp4 AA.exe
├── app/
│   ├── MovToMp4_AA-1.0-SNAPSHOT.jar
│   ├── lib/
│   └── tools/
│       └── ffmpeg/
│           ├── README-FFMPEG.txt
│           ├── LICENSE.txt
│           └── bin/
│               ├── ffmpeg.exe
│               ├── ffprobe.exe
│               └── required DLL files
└── runtime/
```

Users should extract the ZIP first and then run:

```txt
MovToMp4 AA.exe
```

No separate Java or FFmpeg installation should be required when using the portable release.

---

## Running From Source

### Requirements

- JDK 23 or compatible
- Maven
- JavaFX dependencies managed by Maven
- FFmpeg and FFprobe placed inside:

```txt
tools/ffmpeg/bin/
```

### Run from IntelliJ IDEA

Open the project in IntelliJ IDEA and run the main class:

```txt
com.albertroskiapps.movtomp4_aa.Main
```

### Build with Maven

```bash
mvn clean package
```

If Maven is not available from the terminal, use IntelliJ IDEA's Maven tool window:

```txt
Maven → Lifecycle → clean
Maven → Lifecycle → package
```

---

## Creating a Portable Build

A portable Windows build can be created with `jpackage`.

General process:

```txt
1. Build the project with Maven
2. Copy runtime dependencies
3. Prepare package-input folder
4. Copy the tools/ffmpeg folder into package-input
5. Run jpackage with type app-image
6. Compress the generated app folder as a ZIP
7. Upload the ZIP to GitHub Releases
```

---

## GitHub Releases

For normal users, download the ready-to-use portable Windows version from the **Releases** section.

The release ZIP includes:

- The application executable
- The Java runtime
- Required Java dependencies
- FFmpeg and FFprobe binaries
- Required FFmpeg DLL files
- FFmpeg license and notice files

---

## Important Notes

- This application does not claim ownership of FFmpeg.
- FFmpeg is used as an external executable conversion tool.
- FFmpeg has its own license terms.
- If you replace the included FFmpeg build, review the license of the new build.
- If you distribute this application with FFmpeg included, keep the FFmpeg license and notice files included in the package.
- This project is provided as a portfolio / educational desktop application.

---

## Author

Developed by **ALBERTROSKIAPPS**.

---

## License

This project is licensed under the GNU General Public License v3.0.

See:

```txt
LICENSE.txt
```

FFmpeg is distributed under its own license terms. See:

```txt
tools/ffmpeg/LICENSE.txt
tools/ffmpeg/README-FFMPEG.txt
```
