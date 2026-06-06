package com.leandro.producthub.common.util;

import com.leandro.producthub.common.dto.FilePayload;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class FileUtils {
    public static FilePayload extractFileData(MultipartFile multipartFile) {
        return Optional.ofNullable(multipartFile)
                .filter(file -> !file.isEmpty())
                .map(file -> {
                    try {
                        return new FilePayload(
                                file.getOriginalFilename(),
                                getFileExtension(file.getOriginalFilename()),
                                file.getSize(),
                                file.getBytes()
                        );
                    } catch (IOException e) {
                        throw new RuntimeException(
                                String.format(
                                        "Cannot load file content. [file=%s]",
                                        file.getName()
                                ),
                                e
                        );
                    }
                })
                .orElse(null);
    }

    private static String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }

        return fileName.substring(fileName.lastIndexOf('.') + 1);
    }


    public static Path saveFile(FilePayload file) throws IOException {

        Path outputDirectory = Paths.get("files-sent");

        Files.createDirectories(outputDirectory);

        String fileName = buildFileName(file);

        Path outputFile = outputDirectory.resolve(fileName);

        Files.write(outputFile, file.content());

        return outputFile;
    }

    private static String buildFileName(FilePayload file) {

        String fileName = file.fileName();

        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name cannot be null or blank");
        }

        String timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
                .withZone(ZoneOffset.UTC)
                .format(Instant.now());

        if (!fileName.toLowerCase().endsWith("." + file.extension().toLowerCase())) {
            return fileName + "-" + timestamp + "." + file.extension();
        }

        int extensionIndex = fileName.lastIndexOf('.');

        String nameWithoutExtension = fileName.substring(0, extensionIndex);
        String extension = fileName.substring(extensionIndex);

        return nameWithoutExtension + "-" + timestamp + extension;
    }

    public static byte[] loadFileBytes(String filePath) throws IOException {

        Path path = Path.of(filePath);

        if (!Files.exists(path)) {
            throw new IllegalArgumentException(
                    String.format("File not found. [path=%s]", filePath)
            );
        }

        return Files.readAllBytes(path);
    }
}
