package com.pinpype.batman.controllers;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.configs.AppPropertiesConfig;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.UpdateProductDto;
import com.pinpype.batman.dto.UpdateShopDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.FileHelper;
import com.pinpype.batman.helpers.ImageHelper;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.Product;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.Shop;
import com.pinpype.batman.models.User;
import com.pinpype.batman.models.projectors.CheckPointProjector;
import com.pinpype.batman.models.projectors.ShopProjector;
import com.pinpype.batman.models.projectors.SubscriptionTrackingProjector;
import com.pinpype.batman.services.ProductService;
import com.pinpype.batman.services.ShopService;
import com.pinpype.batman.services.UserService;
import com.zaxxer.hikari.HikariDataSource;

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

    @Autowired
    private ShopService shopService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/{prefixPath}")
    public ResponseEntity<Resource> getImage(@RequestParam("q") String q,
            @PathVariable("prefixPath") String prefixpath) throws Exception {
        try {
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

    @PostMapping("/{id}/{type}/{activeSubscriptionTrackingId}")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> uploadImage(HttpServletRequest request,
            @PathVariable Long activeSubscriptionTrackingId,
            @PathVariable("id") Long id, @PathVariable("type") String type,
            @RequestParam("image") MultipartFile file)
            throws Exception {

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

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
                case "shop-logo-image": {
                    if (!activeSession.getIsSuperadmin()) {
                        SubscriptionTrackingProjector activeSubscriptionTracking = activeSession
                                .getIsActiveSubscriptionTracking(activeSubscriptionTrackingId);

                        Optional<ShopProjector> activeShopOptional = activeSubscriptionTracking.getShops().stream()
                                .filter(v -> v.getId().equals(id)).findFirst();

                        if (!activeShopOptional.isPresent()) {
                            throw new HttpException("Shop doesn't exist", HttpStatus.NOT_FOUND);
                        }
                    }

                    String prefixPath = "shop-logo-images/";
                    String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;

                    List<DataFilter> dataFilters = new ArrayList<>();
                    dataFilters.add(new DataFilter("fei", "s.id",
                            DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.EQUAL,
                            DataFormatTypeFilter.STRING, Optional.of(id)));

                    List<Map<String, Object>> activeShops = this.shopService.getAll(connection, dataFilters,
                            Optional.of(List.of()), Optional.of(List.of()));

                    if (activeShops.size() == 0) {
                        throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
                    }

                    Shop activeUser = objectMapper.convertValue(activeShops.get(0), new TypeReference<Shop>() {
                    });

                    String profileImagePath = activeUser.getLogoImagePath();
                    if (profileImagePath != null) {
                        new File(resultUploadPath + "original_" + profileImagePath).delete();
                        new File(resultUploadPath + "compressed_" + profileImagePath).delete();
                    }

                    String uploadedPath = imageHelper.compressAndUploadImage(file, file.getOriginalFilename(),
                            resultUploadPath, 0.7f);
                    imageHelper.saveOriginalImage(file, file.getOriginalFilename(), resultUploadPath);
                    UpdateShopDto updateShopDto = new UpdateShopDto();
                    updateShopDto.setLogoImagePath(uploadedPath);
                    this.shopService.updateOne(connection, activeUser.getId(), updateShopDto);
                }
                    break;
                case "user-profile-image": {

                    if (activeSession.getUserId() != id) {
                        throw new HttpException(MessageHelper.UNABLE_TO_ACCESS_THE_ACT, HttpStatus.BAD_REQUEST);
                    }

                    String prefixPath = "user-profile-images/";
                    String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;

                    List<DataFilter> dataFilters = new ArrayList<>();
                    dataFilters.add(new DataFilter("fei", "u.id",
                            DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.EQUAL,
                            DataFormatTypeFilter.STRING, Optional.of(id)));

                    List<Map<String, Object>> activeUsers = this.userService.getAll(connection, dataFilters,
                            Optional.of(List.of()), Optional.of(List.of()));

                    if (activeUsers.size() == 0) {
                        throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
                    }

                    User activeUser = objectMapper.convertValue(activeUsers.get(0), new TypeReference<User>() {
                    });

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

                case "product-main-image": {

                    if (!activeSession.getIsSuperadmin()) {

                    }

                    String prefixPath = "product-main-images/";
                    String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;

                    List<DataFilter> dataFilters = new ArrayList<>();
                    dataFilters.add(new DataFilter("fei", "p.id",
                            DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.EQUAL,
                            DataFormatTypeFilter.STRING, Optional.of(id)));

                    if (!activeSession.getIsSuperadmin()) {
                        Set<ShopProjector> activeShops = activeSession
                                .getIsActiveSubscriptionTracking(
                                        activeSubscriptionTrackingId)
                                .getShops();

                        if (activeShops
                                .size() == 0) {
                            throw new HttpException("Shop doesn't exist", HttpStatus.NOT_FOUND);
                        }
                        dataFilters.add(new DataFilter("shid", "sh.id", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.ANY,
                                DataFormatTypeFilter.STRING,
                                Optional.of(String.format(" sh.id IN (%s) ",
                                        activeShops.stream()
                                                .map(shop -> String.valueOf(
                                                        shop.getId()))
                                                .collect(Collectors.joining(
                                                        ", "))))));
                    }

                    List<Map<String, Object>> activeProducts = this.productService.getAll(connection, dataFilters,
                            Optional.of(List.of()), Optional.of(List.of()));

                    if (activeProducts.size() == 0) {
                        throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
                    }

                    Product activeProduct = objectMapper.convertValue(activeProducts.get(0),
                            new TypeReference<Product>() {
                            });

                    String originalMainImageFileName = activeProduct.getOriginalMainImageFileName();
                    if (originalMainImageFileName != null) {
                        new File(resultUploadPath + "original_" + originalMainImageFileName).delete();
                        new File(resultUploadPath + "compressed_" + originalMainImageFileName).delete();
                    }

                    String uploadedPath = imageHelper.compressAndUploadImage(file, file.getOriginalFilename(),
                            resultUploadPath, 0.7f);
                    imageHelper.saveOriginalImage(file, file.getOriginalFilename(), resultUploadPath);
                    UpdateProductDto updateProductDto = new UpdateProductDto();
                    updateProductDto.setOriginalMainImageFileName(file.getOriginalFilename());
                    updateProductDto.setMainImagePath(uploadedPath);
                    this.productService.updateOne(connection, activeProduct.getId(), updateProductDto);
                }
                    break;

                default:
                    throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.BAD_REQUEST);
            }

            connection.commit();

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

    @DeleteMapping("/{id}/{type}/{activeSubscriptionTrackingId}")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> deleteImage(HttpServletRequest request,
            @PathVariable Long activeSubscriptionTrackingId,
            @PathVariable("id") Long id, @PathVariable("type") String type) throws Exception {

        Session draftSession = request.getAttribute("activeSession") != null
                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                : new Session();

        CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                new TypeReference<CheckPointProjector>() {
                });

        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();

            switch (type) {
                case "shop-logo-image": {
                    if (!activeSession.getIsSuperadmin()) {
                        SubscriptionTrackingProjector activeSubscriptionTracking = activeSession
                                .getIsActiveSubscriptionTracking(activeSubscriptionTrackingId);

                        Optional<ShopProjector> activeShopOptional = activeSubscriptionTracking.getShops().stream()
                                .filter(v -> v.getId().equals(id)).findFirst();

                        if (!activeShopOptional.isPresent()) {
                            throw new HttpException("Shop doesn't exist", HttpStatus.NOT_FOUND);
                        }
                    }
                    String prefixPath = "shop-logo-images/";
                    String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;

                    List<DataFilter> dataFilters = new ArrayList<>();
                    dataFilters.add(new DataFilter("fei", "s.id",
                            DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.EQUAL,
                            DataFormatTypeFilter.STRING, Optional.of(id)));

                    List<Map<String, Object>> activeShops = this.shopService.getAll(connection, dataFilters,
                            Optional.of(List.of()), Optional.of(List.of()));

                    if (activeShops.size() == 0) {
                        throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
                    }
                    Shop activeShop = objectMapper.convertValue(activeShops.get(0), new TypeReference<Shop>() {
                    });

                    String imagePath = activeShop.getLogoImagePath();
                    new File(resultUploadPath + "original_" + imagePath).delete();
                    new File(resultUploadPath + "compressed_" + imagePath).delete();
                    if (imagePath != null) {
                        UpdateShopDto updateShopDto = new UpdateShopDto();
                        updateShopDto.setClearLogoImagePath(true);
                        this.shopService.updateOne(connection, activeShop.getId(), updateShopDto);
                    }
                }
                    break;
                case "user-profile-image": {

                    if (activeSession.getUserId() != id) {
                        throw new HttpException(MessageHelper.UNABLE_TO_ACCESS_THE_ACT, HttpStatus.BAD_REQUEST);
                    }

                    String prefixPath = "user-profile-images/";
                    String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;

                    List<DataFilter> dataFilters = new ArrayList<>();
                    dataFilters.add(new DataFilter("fei", "u.id",
                            DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.EQUAL,
                            DataFormatTypeFilter.STRING, Optional.of(id)));

                    List<Map<String, Object>> activeUsers = this.userService.getAll(connection, dataFilters,
                            Optional.of(List.of()), Optional.of(List.of()));

                    if (activeUsers.size() == 0) {
                        throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
                    }
                    User activeUser = objectMapper.convertValue(activeUsers.get(0), new TypeReference<User>() {
                    });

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

                case "product-main-image": {

                    String prefixPath = "product-main-images/";
                    String resultUploadPath = appProperties.getUploadImagePath() + prefixPath;

                    List<DataFilter> dataFilters = new ArrayList<>();
                    dataFilters.add(new DataFilter("fei", "p.id",
                            DataTypeFilter.FILTER,
                            DataOperatorTypeFilter.EQUAL,
                            DataFormatTypeFilter.STRING, Optional.of(id)));

                    if (!activeSession.getIsSuperadmin()) {
                        Set<ShopProjector> activeShops = activeSession
                                .getIsActiveSubscriptionTracking(
                                        activeSubscriptionTrackingId)
                                .getShops();

                        if (activeShops
                                .size() == 0) {
                            throw new HttpException("Shop doesn't exist", HttpStatus.NOT_FOUND);
                        }
                        dataFilters.add(new DataFilter("shid", "sh.id", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.ANY,
                                DataFormatTypeFilter.STRING,
                                Optional.of(String.format(" sh.id IN (%s) ",
                                        activeShops.stream()
                                                .map(shop -> String.valueOf(
                                                        shop.getId()))
                                                .collect(Collectors.joining(
                                                        ", "))))));
                    }

                    List<Map<String, Object>> activeProducts = this.productService.getAll(connection, dataFilters,
                            Optional.of(List.of()), Optional.of(List.of()));

                    if (activeProducts.size() == 0) {
                        throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.NOT_FOUND);
                    }
                    Product activeProduct = objectMapper.convertValue(activeProducts.get(0),
                            new TypeReference<Product>() {
                            });

                    String mainImagePath = activeProduct.getMainImagePath();
                    new File(resultUploadPath + "original_" + mainImagePath).delete();
                    new File(resultUploadPath + "compressed_" + mainImagePath).delete();
                    if (mainImagePath != null) {
                        UpdateProductDto updateProductDto = new UpdateProductDto();
                        updateProductDto.setClearMainImagePath(true);
                        updateProductDto.setClearOriginalMainImageFileName(true);
                        this.productService.updateOne(connection, activeProduct.getId(), updateProductDto);
                    }
                }
                    break;
                default:
                    throw new HttpException(MessageHelper.NOT_FOUND, HttpStatus.BAD_REQUEST);
            }

            connection.commit();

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