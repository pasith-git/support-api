package com.pinpype.batman.helpers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
public class FileHelper {

    private String filename = "";

    public String generateFileName() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String timestamp = now.format(formatter);

        String randomUUID = UUID.randomUUID().toString().replace("-", "");

        return timestamp + "_" + randomUUID;
    }

    public String getOnlyFilename(String inputFilename) {
        return inputFilename.substring(0, inputFilename.lastIndexOf('.'));
    }

    public String getOnlyFileExtension(String inputFilename) {
        return inputFilename.substring(inputFilename.lastIndexOf('.') + 1);
    }

    public boolean allowType(String inputType, List<String> allowedType) {
        return allowedType.contains(inputType);
    }

    public boolean allowSize(long inputSize, Long allowedSize) {
        return allowedSize >= inputSize;
    }

    public String save(MultipartFile file, String outputFileName, String outputDir) throws IOException {
        Path outputDirPath = Paths.get(outputDir);

        if (!Files.exists(outputDirPath)) {
            Files.createDirectories(outputDirPath);
        }

        final AtomicInteger count = new AtomicInteger(0);
        String originalFileName = outputFileName
                + "." + getOnlyFileExtension(file.getOriginalFilename());
        File originalFile = new File(outputDir + File.separator + originalFileName);

        try {
            /*
             * Files.walkFileTree(outputDirPath, new SimpleFileVisitor<>() {
             * 
             * @Override
             * public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws
             * IOException {
             * if
             * (file.getFileName().toString().startsWith(getOnlyFilename(outputFileName))) {
             * count.incrementAndGet();
             * }
             * return FileVisitResult.CONTINUE;
             * }
             * });
             * 
             * if (count.get() > 0) {
             * originalFileName = getOnlyFilename(outputFileName)
             * + String.format(" (%d)", count.get()) + "." +
             * getOnlyFileExtensin(outputFileName);
             * }
             */

            /*
             * originalFile = new File(outputDir + File.separator + "" + originalFileName);
             */

            file.transferTo(originalFile);

            return originalFileName;

        } catch (IOException e) {
            throw e;
        }

    }
}
