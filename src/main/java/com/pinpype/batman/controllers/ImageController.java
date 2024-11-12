package com.pinpype.batman.controllers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.configs.AppPropertiesConfig;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.FileHelper;
import com.pinpype.batman.helpers.ImageHelper;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.User;
import com.pinpype.batman.services.UserService;
import com.zaxxer.hikari.HikariDataSource;
import com.pinpype.batman.helpers.MessageHelper;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("${api-prefix}/images")
@Validated
public class ImageController {
    private final List<String> ALLOWED_LIST = Arrays.asList("image/jpeg", "image/jpg", "image/png");
    private final Long MAX_FILE_SIZE = (long) 2 * 1024 * 1024;

    @Autowired
    private HikariConnector hikariConnector;

    @Autowired
    private AppPropertiesConfig appProperties;

    @Autowired
    private ImageHelper imageHelper;

    @Autowired
    private FileHelper fileHelper;

    @Autowired
    private UserService userService;

    @GetMapping("/{prefixPath}")
    public ResponseEntity<Resource> getImage(@RequestParam("q") String q,
            @PathVariable("prefixPath") String prefixpath) throws Exception {
        try {
            // Create the path to the image file
            Path imagePath = Paths.get(appProperties.getUploadImagePath() + prefixpath).resolve(q)
                    .normalize();
            Resource imageResource = new UrlResource(imagePath.toUri());
            String contentType = Files.probeContentType(imagePath);

            if (!imageResource.exists()) {
                throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + imageResource.getFilename() + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .body(imageResource);

        } catch (Exception e) {
            throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/{type}")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> uploadImage(HttpServletRequest request,
            @PathVariable("id") Long id, @PathVariable("type") String type,
            @RequestParam("image") MultipartFile file)
            throws Exception {

        Session activeSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        imageHelper.setFilename(fileHelper.generateFileName());
        if (!imageHelper.allowType(file.getContentType(), ALLOWED_LIST)) {
            throw new HttpException("The image type is not allowed", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        if (!imageHelper.allowSize(file.getSize(), MAX_FILE_SIZE)) {
            throw new HttpException("The image size is exceeded", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();

            switch (type) {
                case "user-profile-image": {

                    if (activeSession.getUserId() != id) {
                        throw new HttpException(MessageHelper.UNABLE_TO_ACCESS_THE_ACT, HttpStatus.BAD_REQUEST);
                    }

                    String prefixPath = "user-profile-images/";
                    String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;

                    User activeUser = this.userService.getById(connection, id);
                    if (activeUser.getId() == null) {
                        throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
                    }

                    String profileImagePath = activeUser.getProfileImagePath();
                    if (profileImagePath != null) {
                        new File(resultUploadPath + "original_" + profileImagePath).delete();
                        new File(resultUploadPath + "compressed_" + profileImagePath).delete();
                    }

                    String uploadedPath = imageHelper.compressAndUploadImage(file, file.getOriginalFilename(),
                            resultUploadPath, 0.7f);
                    imageHelper.saveOriginalImage(file, file.getOriginalFilename(), resultUploadPath);
                    UpdateUserDto updateUserDto = new UpdateUserDto();
                    updateUserDto.setProfileImagePath(uploadedPath);
                    this.userService.updateOne(connection, activeUser.getId(), updateUserDto);
                }
                    break;

                default:
                    throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.BAD_REQUEST);
            }

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage("Uploaded the image successfully")
                    .getResponse());
        } catch (Exception e) {
            if (connection != null) {
                try {
                    connection.rollback();
                    throw e;
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                    throw e;
                }
            }
            e.printStackTrace();
            throw e;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }

    }

    @DeleteMapping("/{id}/{type}")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> deleteImage(HttpServletRequest request,
            @PathVariable("id") Long id, @PathVariable("type") String type) throws Exception {

        Session activeSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();

            switch (type) {
                case "user-profile-image": {

                    if (activeSession.getUserId() != id) {
                        throw new HttpException(MessageHelper.UNABLE_TO_ACCESS_THE_ACT, HttpStatus.BAD_REQUEST);
                    }

                    String prefixPath = "user-profile-images/";
                    String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;
                    User activeUser = this.userService.getById(connection, id);
                    if (activeUser.getId() == null) {
                        throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
                    }
                    String imagePath = activeUser.getProfileImagePath();
                    new File(resultUploadPath + "original_" + imagePath).delete();
                    new File(resultUploadPath + "compressed_" + imagePath).delete();
                    if (imagePath != null) {
                        UpdateUserDto updateUserDto = new UpdateUserDto();
                        updateUserDto.setClearProfileImagePath(true);
                        this.userService.updateOne(connection, activeUser.getId(), updateUserDto);
                    }
                }
                    break;
                default:
                    throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.BAD_REQUEST);
            }

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setMessage("Deleted the image successfully")
                    .getResponse());
        } catch (Exception e) {
            if (connection != null) {
                try {
                    connection.rollback();
                    throw e;
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                    throw e;
                }
            }
            e.printStackTrace();
            throw e;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }

    }

}