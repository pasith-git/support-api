package com.pinpype.batman.helpers;


import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
public class ImageHelper {

    private FileHelper fileHelper;
    private String filename;

    public ImageHelper(FileHelper fileHelper) {
        this.fileHelper = fileHelper;
    }

    public boolean allowType(String inputType, List<String> allowedType) {
        return allowedType.contains(inputType);
    }

    public boolean allowSize(long inputSize, Long allowedSize) {
        return allowedSize >= inputSize;
    }

    public String saveOriginalImage(MultipartFile file, String outputFileName, String outputDir) throws IOException {
        Path outputDirPath = Paths.get(outputDir);
        if (!Files.exists(outputDirPath)) {
            Files.createDirectories(outputDirPath);
        }

        String originalFilePath = this.fileHelper.getOnlyFilename(outputFileName) + "_" + this.filename
                + "." + this.fileHelper.getOnlyFileExtension(outputFileName);
        File originalFile = new File(outputDir + File.separator + "original_" + originalFilePath);
        file.transferTo(originalFile);

        return originalFilePath;
    }

    public String compressAndUploadImage(MultipartFile file, String outputFileName, String outputDir, float quality)
            throws IOException {
        Path outputDirPath = Paths.get(outputDir);
        if (!Files.exists(outputDirPath)) {
            Files.createDirectories(outputDirPath);
        }

        BufferedImage inputImage = ImageIO.read(file.getInputStream());

        BufferedImage compressedImage = compressImage(inputImage, quality);

        String outputImagePath = this.fileHelper.getOnlyFilename(outputFileName) + "_" + this.filename
                + "." + this.fileHelper.getOnlyFileExtension(outputFileName);
        File outputFile = new File(outputDir + File.separator + "compressed_" + outputImagePath);
        ImageIO.write(compressedImage, "jpg", outputFile);

        return outputImagePath;
    }

    private BufferedImage compressImage(BufferedImage image, float quality) {
        int newWidth = image.getWidth() / 2;
        int newHeight = image.getHeight() / 2;

        BufferedImage compressedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = compressedImage.createGraphics();
        g2d.drawImage(image, 0, 0, newWidth, newHeight, null);
        g2d.dispose();

        return compressedImage;
    }

}
