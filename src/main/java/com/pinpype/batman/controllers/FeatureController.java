package com.pinpype.batman.controllers;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinpype.batman.aspect.WithAuthentication;
import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateOrderDetailDto;
import com.pinpype.batman.dto.CreateOrderDto;
import com.pinpype.batman.dto.CreateSellProductDetailsDto;
import com.pinpype.batman.dto.CreateSellProductsDto;
import com.pinpype.batman.dto.CreateSubscriptionPaymentDto;
import com.pinpype.batman.dto.CreateSubscriptionTrackingDto;
import com.pinpype.batman.dto.CreateWalletDto;
import com.pinpype.batman.dto.CreateWalletTransactionDto;
import com.pinpype.batman.dto.EditOrderDto;
import com.pinpype.batman.dto.SubscribePlanDto;
import com.pinpype.batman.dto.UpdateOrderDto;
import com.pinpype.batman.dto.UpdateProductStockDto;
import com.pinpype.batman.dto.UpdateSubscriptionTrackingDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.dto.UpdateWalletDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.generator.RefGenerator;
import com.pinpype.batman.helpers.generator.WalletGenerator;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.Order;
import com.pinpype.batman.models.ProductStock;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.models.SubscriptionPayment;
import com.pinpype.batman.models.SubscriptionPaymentStatus;
import com.pinpype.batman.models.SubscriptionPlan;
import com.pinpype.batman.models.SubscriptionTracking;
import com.pinpype.batman.models.SubscriptionTrackingStatus;
import com.pinpype.batman.models.Vat;
import com.pinpype.batman.models.Wallet;
import com.pinpype.batman.models.WalletProcessType;
import com.pinpype.batman.models.projectors.CheckPointProjector;
import com.pinpype.batman.models.projectors.MyPlanProjector;
import com.pinpype.batman.models.projectors.MyWalletProjector;
import com.pinpype.batman.models.projectors.SubscriptionTrackingProjector;
import com.pinpype.batman.services.OrderService;
import com.pinpype.batman.services.ProductStockService;
import com.pinpype.batman.services.SubscriptionPaymentService;
import com.pinpype.batman.services.SubscriptionPlanService;
import com.pinpype.batman.services.SubscriptionTrackingService;
import com.pinpype.batman.services.UserService;
import com.pinpype.batman.services.VatService;
import com.pinpype.batman.services.WalletService;
import com.pinpype.batman.services.WalletTransactionService;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}/features")
@Validated
public class FeatureController {
        private static final Logger logger = LogManager.getLogger(FeatureController.class);

        @Autowired
        private HikariConnector hikariConnector;

        @Autowired
        private UserService userService;

        @Autowired
        private VatService vatService;

        @Autowired
        private WalletService walletService;

        @Autowired
        private WalletTransactionService walletTransactionService;

        @Autowired
        private SubscriptionPaymentService subscriptionPaymentService;

        @Autowired
        private SubscriptionPlanService subscriptionPlanService;

        @Autowired
        private SubscriptionTrackingService subscriptionTrackingService;

        @Autowired
        private OrderService orderService;

        @Autowired
        private ProductStockService productStockService;

        @Autowired
        private ObjectMapper objectMapper;

        @PutMapping("/edit-orders")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> editOrders(HttpServletRequest request,
                        @RequestParam(name = "filter_equal_by_subscription_tracking_id", required = false) Optional<String> filterEqualBySubscriptionTrackingId,
                        @Valid @RequestBody EditOrderDto inputDto,
                        HttpServletResponse response) throws Exception {

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                SubscriptionTrackingProjector activeSubscriptionTracking = activeSession
                                .getIsActiveSubscriptionTracking(Long.parseLong(
                                                filterEqualBySubscriptionTrackingId.get()));

                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        connection.setAutoCommit(false);

                        List<DataFilter> orderFilters = new ArrayList<>();

                        orderFilters.add(new DataFilter("opstid", "op.subscription_tracking_id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.NUMBER, Optional.of(activeSubscriptionTracking.getId())));

                        List<Map<String, Object>> baseOrders = this.orderService.getAll(
                                        connection, orderFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()));

                        if (baseOrders.size() == 0) {
                                throw new HttpException("Order not found", HttpStatus.NOT_FOUND);
                        }

                        Order activeOrder = this.objectMapper.convertValue(baseOrders.get(0),
                                        new TypeReference<Order>() {
                                        });

                        if (inputDto.getDetails().size() > 0) {

                                List<DataFilter> productStockFilters = new ArrayList<>();

                                productStockFilters.add(new DataFilter("feid", "ps.id", DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.ANY,
                                                DataFormatTypeFilter.STRING,
                                                Optional.of(String.format(" ps.id IN (%s) ",
                                                                inputDto.getDetails().stream()
                                                                                .map(v -> String.valueOf(
                                                                                                v.getProductStockId()))
                                                                                .collect(Collectors.joining(", "))))));

                                List<Map<String, Object>> baseActiveProductStocks = this.productStockService.getAll(
                                                connection, productStockFilters,
                                                Optional.of(List.of()),
                                                Optional.of(List.of()));

                                if (inputDto.getDetails().size() != baseActiveProductStocks.size()) {
                                        throw new HttpException("Some of product stocks is not found",
                                                        HttpStatus.NOT_FOUND);
                                }

                                Set<ProductStock> activeProductStocks = objectMapper.convertValue(
                                                baseActiveProductStocks,
                                                new TypeReference<Set<ProductStock>>() {
                                                });

                                Map<Long, CreateSellProductDetailsDto> detailsMap = inputDto.getDetails().stream()
                                                .collect(Collectors.toMap(
                                                                CreateSellProductDetailsDto::getProductStockId,
                                                                dto -> dto));

                                UpdateOrderDto updateOrderDto = new UpdateOrderDto();

                                Set<CreateOrderDetailDto> createOrderDetailDtos = new LinkedHashSet<>();

                                BigDecimal totalPrice = new BigDecimal(0);

                                for (ProductStock activeProductStock : activeProductStocks) {
                                        CreateSellProductDetailsDto createSellProductDetailsDto = detailsMap
                                                        .get(activeProductStock.getId());

                                        if (createSellProductDetailsDto != null) {
                                                if (createSellProductDetailsDto.getQuantity() > activeProductStock
                                                                .getQuantity()) {
                                                        throw new HttpException("Insufficient stock",
                                                                        HttpStatus.BAD_REQUEST);
                                                }

                                                UpdateProductStockDto updateProductStockDto = new UpdateProductStockDto();
                                                updateProductStockDto.setAction("DECREASE");
                                                updateProductStockDto
                                                                .setQuantity(createSellProductDetailsDto.getQuantity());

                                                this.productStockService.updateOne(connection,
                                                                activeProductStock.getId(),
                                                                updateProductStockDto);

                                                CreateOrderDetailDto createOrderDetailDto = new CreateOrderDetailDto();
                                                createOrderDetailDto.setProductStockId(activeProductStock.getId());
                                                createOrderDetailDto.setPrice(activeProductStock.getPrice());
                                                createOrderDetailDto
                                                                .setQuantity(createSellProductDetailsDto.getQuantity());
                                                createOrderDetailDto.setLatestStock(activeProductStock.getQuantity());
                                                createOrderDetailDtos.add(createOrderDetailDto);

                                                BigDecimal subtotal = activeProductStock.getPrice().multiply(
                                                                BigDecimal.valueOf(createSellProductDetailsDto
                                                                                .getQuantity()));

                                                totalPrice = totalPrice.add(subtotal);
                                        }
                                }

                                List<DataFilter> vatFilters = new ArrayList<>();

                                vatFilters.add(new DataFilter("feid", "v.name", DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.STRING,
                                                Optional.of("lao-vat")));

                                List<Map<String, Object>> baseVats = this.vatService.getAll(
                                                connection, vatFilters,
                                                Optional.of(List.of()),
                                                Optional.of(List.of()));

                                if (baseVats.size() > 0) {
                                        Vat activeVat = objectMapper.convertValue(baseVats.get(0),
                                                        new TypeReference<Vat>() {
                                                        });
                                        updateOrderDto.setTotalPriceWithVat(
                                                        totalPrice.add(totalPrice.multiply(activeVat.getRate())));
                                }

                                if (inputDto.getReceivedAmount().compareTo(totalPrice) == -1) {
                                        throw new HttpException("Insufficient amount", HttpStatus.BAD_REQUEST);
                                }

                                updateOrderDto.setReceivedAmount(inputDto.getReceivedAmount());
                                updateOrderDto.setOrderDetails(createOrderDetailDtos);
                                updateOrderDto.setTotalPrice(totalPrice);
                                updateOrderDto.setStatus(inputDto.getStatus().toString());
                                updateOrderDto.setPaymentType(inputDto.getPaymentType().toString());
                                updateOrderDto.setOperatedAt(
                                                DateHelper.convertLocalDateTimeToString(LocalDateTime.now(),
                                                                DateHelper.DATE_TIME));
                                updateOrderDto.setDescription(inputDto.getDescription());

                                this.orderService.updateOne(connection, inputDto.getOrderId(), updateOrderDto);

                        }
                        

                        connection.commit();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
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

        @PostMapping("/sell-products")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> sellProducts(HttpServletRequest request,
                        @RequestParam(name = "filter_equal_by_subscription_tracking_id", required = false) Optional<String> filterEqualBySubscriptionTrackingId,
                        @Valid @RequestBody CreateSellProductsDto inputDto,
                        HttpServletResponse response) throws Exception {

                Session draftSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                CheckPointProjector activeSession = objectMapper.convertValue(draftSession,
                                new TypeReference<CheckPointProjector>() {
                                });

                activeSession.getIsActiveSubscriptionTracking(Long.parseLong(
                                filterEqualBySubscriptionTrackingId.get()));

                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        connection.setAutoCommit(false);

                        List<DataFilter> productStockFilters = new ArrayList<>();

                        productStockFilters.add(new DataFilter("feid", "ps.id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.ANY,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of(String.format(" ps.id IN (%s) ",
                                                        inputDto.getDetails().stream()
                                                                        .map(v -> String.valueOf(v.getProductStockId()))
                                                                        .collect(Collectors.joining(", "))))));

                        List<Map<String, Object>> baseActiveProductStocks = this.productStockService.getAll(
                                        connection, productStockFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()));

                        if (inputDto.getDetails().size() != baseActiveProductStocks.size()) {
                                throw new HttpException("Some of product stocks is not found", HttpStatus.NOT_FOUND);
                        }

                        Set<ProductStock> activeProductStocks = objectMapper.convertValue(baseActiveProductStocks,
                                        new TypeReference<Set<ProductStock>>() {
                                        });

                        Map<Long, CreateSellProductDetailsDto> detailsMap = inputDto.getDetails().stream()
                                        .collect(Collectors.toMap(CreateSellProductDetailsDto::getProductStockId,
                                                        dto -> dto));

                        CreateOrderDto createOrderDto = new CreateOrderDto();

                        Set<CreateOrderDetailDto> createOrderDetailDtos = new LinkedHashSet<>();

                        BigDecimal totalPrice = new BigDecimal(0);

                        for (ProductStock activeProductStock : activeProductStocks) {
                                CreateSellProductDetailsDto createSellProductDetailsDto = detailsMap
                                                .get(activeProductStock.getId());

                                if (createSellProductDetailsDto != null) {
                                        if (createSellProductDetailsDto.getQuantity() > activeProductStock
                                                        .getQuantity()) {
                                                throw new HttpException("Insufficient stock", HttpStatus.BAD_REQUEST);
                                        }

                                        UpdateProductStockDto updateProductStockDto = new UpdateProductStockDto();
                                        updateProductStockDto.setAction("DECREASE");
                                        updateProductStockDto.setQuantity(createSellProductDetailsDto.getQuantity());

                                        this.productStockService.updateOne(connection, activeProductStock.getId(),
                                                        updateProductStockDto);

                                        CreateOrderDetailDto createOrderDetailDto = new CreateOrderDetailDto();
                                        createOrderDetailDto.setProductStockId(activeProductStock.getId());
                                        createOrderDetailDto.setPrice(activeProductStock.getPrice());
                                        createOrderDetailDto.setQuantity(createSellProductDetailsDto.getQuantity());
                                        createOrderDetailDto.setLatestStock(activeProductStock.getQuantity());
                                        createOrderDetailDtos.add(createOrderDetailDto);

                                        BigDecimal subtotal = activeProductStock.getPrice().multiply(
                                                        BigDecimal.valueOf(createSellProductDetailsDto.getQuantity()));

                                        totalPrice = totalPrice.add(subtotal);
                                }
                        }

                        List<DataFilter> vatFilters = new ArrayList<>();

                        vatFilters.add(new DataFilter("feid", "v.name", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING,
                                        Optional.of("lao-vat")));

                        List<Map<String, Object>> baseVats = this.vatService.getAll(
                                        connection, vatFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()));

                        if (baseVats.size() > 0) {
                                Vat activeVat = objectMapper.convertValue(baseVats.get(0),
                                                new TypeReference<Vat>() {
                                                });
                                createOrderDto.setTotalPriceWithVat(
                                                totalPrice.add(totalPrice.multiply(activeVat.getRate())));
                        }

                        if (inputDto.getReceivedAmount().compareTo(totalPrice) == -1) {
                                throw new HttpException("Insufficient amount", HttpStatus.BAD_REQUEST);
                        }

                        Long orderCount = this.orderService.getCount(connection, new ArrayList<>()) + 1;

                        if (inputDto.getOrderRef().equals(null)) {
                                createOrderDto.setOrderRef(RefGenerator.generateOrderRef(orderCount.intValue()));
                        } else {
                                createOrderDto.setOrderRef(inputDto.getOrderRef());
                        }
                        createOrderDto.setReceivedAmount(inputDto.getReceivedAmount());
                        createOrderDto.setOrderDetails(createOrderDetailDtos);
                        createOrderDto.setTotalPrice(totalPrice);
                        createOrderDto.setStatus(inputDto.getStatus().toString());
                        createOrderDto.setPaymentType(inputDto.getPaymentType().toString());
                        createOrderDto.setCustomerId(inputDto.getCustomerId());
                        createOrderDto.setOperatedId(activeSession.getUserId());
                        createOrderDto.setOperatedAt(
                                        DateHelper.convertLocalDateTimeToString(LocalDateTime.now(),
                                                        DateHelper.DATE_TIME));
                        createOrderDto.setDescription(inputDto.getDescription());

                        Map<String, Object> activeOrder = this.orderService.createOne(connection, createOrderDto);

                        connection.commit();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(activeOrder)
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

        @GetMapping("/my-plan")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> getMyPlan(HttpServletRequest request,
                        HttpServletResponse response) throws Exception {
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

                        List<DataFilter> dataFilters = new ArrayList<>();

                        dataFilters.add(new DataFilter("feuid", "st.user_id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING, Optional.of(activeSession.getUserId())));

                        List<Map<String, Object>> actionSubscriptionTrackings = this.subscriptionTrackingService.getAll(
                                        connection, dataFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()));

                        MyPlanProjector activeWallet = null;

                        if (actionSubscriptionTrackings.size() > 0) {
                                activeWallet = objectMapper.convertValue(actionSubscriptionTrackings.get(0),
                                                new TypeReference<MyPlanProjector>() {
                                                });
                        }

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setData(activeWallet)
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

        @GetMapping("/my-wallet")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> getMyWallet(HttpServletRequest request,
                        HttpServletResponse response,
                        @RequestParam(name = "filter_equal_by_name", required = true) Optional<String> filterEqualByName)
                        throws Exception {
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

                        List<DataFilter> dataFilters = new ArrayList<>();

                        dataFilters.add(new DataFilter("feuid", "w.user_id", DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING, Optional.of(activeSession.getUserId())));
                        if (filterEqualByName.isPresent()) {
                                dataFilters.add(new DataFilter("fen", "w.name", DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.STRING, filterEqualByName));
                        }

                        List<Map<String, Object>> actionWallets = this.walletService.getAll(connection, dataFilters,
                                        Optional.of(List.of()),
                                        Optional.of(List.of()));

                        if (actionWallets.size() == 0) {
                                throw new HttpException("You have to connect your wallet first", HttpStatus.NOT_FOUND);
                        }

                        Set<MyWalletProjector> activeWallet = objectMapper.convertValue(actionWallets,
                                        new TypeReference<Set<MyWalletProjector>>() {

                                        });

                        /*
                         * List<DataFilter> walletTransactionDataFilters = new ArrayList<>();
                         * 
                         * walletTransactionDataFilters.add(new DataFilter("fewid", "wt.wallet_id",
                         * DataTypeFilter.FILTER,
                         * DataOperatorTypeFilter.EQUAL,
                         * DataFormatTypeFilter.STRING, Optional.of(activeWallet.getId())));
                         * 
                         * List<Map<String, Object>> baseActionWalletTransactions =
                         * this.walletTransactionService.getAll(
                         * connection,
                         * walletTransactionDataFilters,
                         * Optional.of(List.of()),
                         * Optional.of(List.of()));
                         * 
                         * Set<MyWalletTransactionProjector> activeWalletTransactions =
                         * objectMapper.convertValue(
                         * baseActionWalletTransactions,
                         * new TypeReference<Set<MyWalletTransactionProjector>>() {
                         * });
                         * 
                         * activeWallet.setHistories(activeWalletTransactions);
                         */

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setData(activeWallet)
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

        @PostMapping("/connect-wallet")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> connectWalletToUser(HttpServletRequest request,
                        HttpServletResponse response) throws Exception {

                Session activeSession = request.getAttribute("activeSession") != null
                                ? Optional.of((Session) request.getAttribute("activeSession")).get()
                                : new Session();

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                HikariDataSource dataSource = hikariConnector.connect();
                Connection connection = null;
                try {
                        connection = dataSource.getConnection();
                        Long walletOrder = walletService.getCount(connection, dataFilters) + 1;

                        CreateWalletDto createWalletDto = new CreateWalletDto();
                        createWalletDto.setName("default");
                        createWalletDto.setRefNumber(
                                        String.format("default-%07d-%s", walletOrder,
                                                        WalletGenerator.generateRefNumber()));
                        createWalletDto.setUserId(activeSession.getUserId());
                        createWalletDto.setIsActive(true);

                        Map<String, Object> createdWallet = this.walletService.createOne(connection, createWalletDto);

                        connection.commit();

                        Wallet activeWallet = objectMapper.convertValue(createdWallet, new TypeReference<Wallet>() {

                        });

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setTimestamp()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                        .setData(createdWallet)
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

        @PostMapping("/subscribe-plan")
        @WithAuthentication
        public ResponseEntity<Map<String, Object>> subscribePlan(HttpServletRequest request,
                        @RequestBody SubscribePlanDto inputDto) throws Exception {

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
                        connection.setAutoCommit(false);

                        List<DataFilter> walletDataQueryFilters = new ArrayList<>();

                        walletDataQueryFilters.add(new DataFilter("fei", "w.id",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING, Optional.of(inputDto.getWalletId())));

                        List<Map<String, Object>> activeWallets = this.walletService.getAll(connection,
                                        walletDataQueryFilters,
                                        Optional.of(List.of()), Optional.of(List.of()));

                        if (activeWallets.size() == 0) {
                                throw new HttpException("Wallet not found", HttpStatus.BAD_REQUEST);
                        }

                        Wallet activeWallet = objectMapper.convertValue(activeWallets.get(0),
                                        new TypeReference<Wallet>() {
                                        });

                        if (!activeWallet.getIsActive()) {
                                throw new HttpException("Wallet is unactivated", HttpStatus.BAD_REQUEST);
                        }

                        List<DataFilter> subscriptionPlanDataQueryFilters = new ArrayList<>();

                        subscriptionPlanDataQueryFilters.add(new DataFilter("fei", "sp.id",
                                        DataTypeFilter.FILTER,
                                        DataOperatorTypeFilter.EQUAL,
                                        DataFormatTypeFilter.STRING, Optional.of(inputDto.getPlanId())));

                        List<Map<String, Object>> activeSubscriptionPlans = this.subscriptionPlanService.getAll(
                                        connection,
                                        subscriptionPlanDataQueryFilters,
                                        Optional.of(List.of()), Optional.of(List.of()));

                        if (activeSubscriptionPlans.size() == 0) {
                                throw new HttpException("Plan Not found", HttpStatus.BAD_REQUEST);
                        }

                        SubscriptionPlan activeSubscriptionPlan = objectMapper.convertValue(
                                        activeSubscriptionPlans.get(0),
                                        new TypeReference<SubscriptionPlan>() {
                                        });

                        if (activeWallet.getAmount().add(activeSubscriptionPlan.getPrice())
                                        .compareTo(activeSubscriptionPlan.getPrice()) == -1) {
                                throw new HttpException("Insufficient funds", HttpStatus.BAD_REQUEST);
                        }

                        CreateSubscriptionPaymentDto createSubscriptionPaymentDto = new CreateSubscriptionPaymentDto();

                        createSubscriptionPaymentDto.setSubscriptionPlanId(inputDto.getPlanId());
                        createSubscriptionPaymentDto.setAmountPaid(activeSubscriptionPlan.getPrice());
                        createSubscriptionPaymentDto
                                        .setDescription(String.format("%s||%s", "Paid a plan", inputDto.getType()));
                        createSubscriptionPaymentDto.setStatus(SubscriptionPaymentStatus.NORMAL);
                        createSubscriptionPaymentDto.setUserId(activeSession.getUserId());

                        Map<String, Object> baseActiveSubscriptionPayment = this.subscriptionPaymentService
                                        .createOne(connection, createSubscriptionPaymentDto);

                        SubscriptionPayment activeSubscriptionPayment = objectMapper.convertValue(
                                        baseActiveSubscriptionPayment, new TypeReference<SubscriptionPayment>() {
                                        });

                        switch (inputDto.getType()) {
                                case "new": {
                                        if (draftSession.getUser().getSubscriptionTrackings().size() > 0) {
                                                throw new HttpException(
                                                                "Unable to obtain a new one. Contact the administrator for more details",
                                                                HttpStatus.NOT_FOUND);
                                        }

                                        SubscriptionTracking activeSubscriptionTrackingForNew = objectMapper
                                                        .convertValue(new ArrayList<>(draftSession.getUser()
                                                                        .getSubscriptionTrackings()).get(0),
                                                                        new TypeReference<SubscriptionTracking>() {
                                                                        });
                                        try {
                                                activeSession.getIsActiveSubscriptionTracking(
                                                                activeSubscriptionTrackingForNew.getId());
                                                throw new HttpException(
                                                                "Your current plan is still active and running. Contact the administrator for more details",
                                                                HttpStatus.CONFLICT);
                                        } catch (Exception e) {
                                                ;
                                        }

                                        CreateSubscriptionTrackingDto createSubscriptionTrackingDto = new CreateSubscriptionTrackingDto();

                                        createSubscriptionTrackingDto.setUserId(activeSession.getUserId());
                                        createSubscriptionTrackingDto
                                                        .setSubscriptionPaymentId(activeSubscriptionPayment.getId());
                                        createSubscriptionTrackingDto.setAmountPaid(activeSubscriptionPlan.getPrice());
                                        createSubscriptionPaymentDto.setDescription("Get a new plan");
                                        createSubscriptionTrackingDto
                                                        .setStatus(SubscriptionTrackingStatus.ACTIVE.toString());
                                        createSubscriptionTrackingDto.setStartDate(DateHelper
                                                        .convertLocalDateTimeToString(LocalDateTime.now(),
                                                                        DateHelper.DATE_TIME));
                                        createSubscriptionTrackingDto.setAutoRenew(false);
                                        createSubscriptionTrackingDto.setEndDate(
                                                        DateHelper
                                                                        .convertLocalDateTimeToString(
                                                                                        LocalDateTime.now().plusDays(
                                                                                                        activeSubscriptionPlan
                                                                                                                        .getDurationInDays()),
                                                                                        DateHelper.DATE_TIME));

                                        Map<String, Object> baseCreatedSubscriptionTracking = this.subscriptionTrackingService
                                                        .createOne(connection,
                                                                        createSubscriptionTrackingDto);

                                        SubscriptionTracking createdSubscriptionTracking = objectMapper
                                                        .convertValue(baseCreatedSubscriptionTracking,
                                                                        new TypeReference<SubscriptionTracking>() {
                                                                        });

                                        UpdateUserDto updateUserDto = new UpdateUserDto();
                                        updateUserDto.setSubscriptionTrackingId(createdSubscriptionTracking.getId());
                                        this.userService.updateOne(connection, activeSession.getUserId(),
                                                        updateUserDto);

                                }
                                        break;

                                case "renew": {
                                        if (draftSession.getUser().getSubscriptionTrackings().size() == 0) {
                                                throw new HttpException("No subscription found to renew",
                                                                HttpStatus.NOT_FOUND);
                                        }

                                        SubscriptionTracking activeSubscriptionTrackingForRenewal = objectMapper
                                                        .convertValue(new ArrayList<>(draftSession.getUser()
                                                                        .getSubscriptionTrackings()).get(0),
                                                                        new TypeReference<SubscriptionTracking>() {
                                                                        });

                                        if (activeSubscriptionTrackingForRenewal.getAmountPaid()
                                                        .compareTo(activeSubscriptionPlan.getPrice()) == 1) {
                                                throw new HttpException("Unable to downgrade a plan",
                                                                HttpStatus.CONFLICT);
                                        }

                                        try {
                                                activeSession.getIsActiveSubscriptionTracking(
                                                                activeSubscriptionTrackingForRenewal.getId());
                                                throw new HttpException(
                                                                "Your current plan is still active and running. Contact the administrator for more details",
                                                                HttpStatus.CONFLICT);
                                        } catch (Exception e) {
                                                ;
                                        }

                                        /*
                                         * if
                                         * (!activeSubscriptionPlan.getId().equals(activeSubscriptionTrackingForRenewal
                                         * .getSubscriptionPayment().getSubscriptionPlanId())) {
                                         * throw new HttpException(
                                         * "Unable to renew. Contact the administrator for more details",
                                         * HttpStatus.NOT_FOUND);
                                         * }
                                         */

                                        UpdateSubscriptionTrackingDto updateSubscriptionTrackingDto = new UpdateSubscriptionTrackingDto();
                                        updateSubscriptionTrackingDto.setAmountPaid(activeSubscriptionPlan.getPrice());
                                        updateSubscriptionTrackingDto.setDescription("Renew a plan");
                                        updateSubscriptionTrackingDto
                                                        .setSubscriptionPaymentId(activeSubscriptionPayment.getId());
                                        updateSubscriptionTrackingDto
                                                        .setStatus(SubscriptionTrackingStatus.ACTIVE.toString());
                                        updateSubscriptionTrackingDto.setStartDate(DateHelper
                                                        .convertLocalDateTimeToString(LocalDateTime.now(),
                                                                        DateHelper.DATE_TIME));
                                        updateSubscriptionTrackingDto.setEndDate(
                                                        DateHelper
                                                                        .convertLocalDateTimeToString(
                                                                                        LocalDateTime.now().plusDays(
                                                                                                        activeSubscriptionPlan
                                                                                                                        .getDurationInDays()),
                                                                                        DateHelper.DATE_TIME));
                                        this.subscriptionTrackingService.updateOne(connection,
                                                        activeSubscriptionTrackingForRenewal.getId(),
                                                        updateSubscriptionTrackingDto);

                                }

                                        break;
                                default:
                                        throw new HttpException("Wrong given type", HttpStatus.BAD_REQUEST);
                        }

                        UpdateWalletDto updateWalletDto = new UpdateWalletDto();
                        updateWalletDto.setAction(WalletProcessType.DEDUCT.toString());
                        updateWalletDto.setAmount(activeSubscriptionPlan.getPrice());

                        this.walletService.updateOne(connection, activeWallet.getId(), updateWalletDto);

                        CreateWalletTransactionDto createWalletTransactionDto = new CreateWalletTransactionDto();
                        createWalletTransactionDto.setWalletId(inputDto.getWalletId());
                        createWalletTransactionDto.setDescription("Paid a plan");
                        createWalletTransactionDto.setAmount(activeSubscriptionPlan.getPrice());
                        createWalletTransactionDto.setTransactionType(WalletProcessType.DEDUCT.toString());

                        this.walletTransactionService.createOne(connection, createWalletTransactionDto);

                        connection.commit();

                        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                        .setMethod(request.getMethod())
                                        .setPath(request.getRequestURI())
                                        .setStatus(HttpStatus.OK)
                                        .setMessage("Paid a plan successfully")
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
