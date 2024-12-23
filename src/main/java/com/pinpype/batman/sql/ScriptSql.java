package com.pinpype.batman.sql;

public class ScriptSql {
        public static String createUserTable = "CREATE TABLE users (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    username VARCHAR(50) NOT NULL UNIQUE,\n" + //
                        "    email VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    password VARCHAR(255) NOT NULL,\n" + //
                        "    subscription_tracking_id BIGINT,\n" + //
                        "    FOREIGN KEY (subscription_tracking_id) REFERENCES subscription_trackings(id),\n" + //
                        "    is_active TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    last_login DATETIME NULL,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createRoleTable = "CREATE TABLE roles (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(50) NOT NULL UNIQUE,\n" + //
                        "    description TEXT,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createUserRoleTable = "CREATE TABLE user_roles (\n" + //
                        "    user_id BIGINT NOT NULL,\n" + //
                        "    role_id BIGINT NOT NULL,\n" + //
                        "    PRIMARY KEY (user_id, role_id),\n" + //
                        "    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,\n" + //
                        "    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE\n" + //
                        ");";

        public static String createSessionTable = "CREATE TABLE sessions (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    auth_token VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    auth_token_expiry DATETIME NOT NULL,\n" + //
                        "    refresh_token VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    refresh_token_expiry DATETIME NOT NULL,\n" + //
                        "    ip_address VARCHAR(45) NOT NULL,\n" + //
                        "    user_agent VARCHAR(255) NOT NULL,\n" + //
                        "    user_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL,\n" + //
                        "    UNIQUE (user_id, user_agent, ip_address)\n" + //
                        ");";;

        public static String createWalletTable = "CREATE TABLE wallets (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(255) NOT NULL,\n" + //
                        "    ref_number VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,\n" + //
                        "    user_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL,\n" + //
                        "    is_active TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    UNIQUE (name, user_id)\n" + //
                        ");";;

        public static String createWalletTransactionTable = "CREATE TABLE wallet_transactions (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    wallet_id BIGINT NOT NULL,\n" + //
                        "    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,\n" + //
                        "    amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00 CHECK (amount >= 0),\n" + //
                        "    FOREIGN KEY (wallet_id) REFERENCES wallets(id),\n" + //
                        "    description TEXT,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";;

        public static String createSubscriptionPlan = "CREATE OR REPLACE TABLE subscription_plans (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(50) NOT NULL,\n" + //
                        "    price DECIMAL(15,2) NOT NULL CHECK (price >= 0),\n" + //
                        "    description TEXT,\n" + //
                        "    duration_in_days INT NOT NULL,\n" + // 30 days and 365 days
                        "    shop_limit INT NOT NULL CHECK (shop_limit >= 1),\n" +
                        "    user_limit INT NOT NULL CHECK (user_limit >= 1),\n" +
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL,\n" + //
                        "    UNIQUE (name, duration_in_days)\n" + //
                        ");";;

        public static String createSubscriptionPayment = "CREATE TABLE subscription_payments (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    user_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (user_id) REFERENCES users(id),\n" + //
                        "    subscription_plan_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (subscription_plan_id) REFERENCES subscription_plans(id),\n" + //
                        "    amount_paid DECIMAL(15, 2) NOT NULL DEFAULT 0.00 CHECK (amount_paid >= 0),\n" + //
                        "    status ENUM('UPGRADE', 'DOWNGRADE', 'NORMAL', 'RENEW', 'CANCEL') NOT NULL,\n" + //
                        "    shop_limit INT NOT NULL CHECK (shop_limit >= 1),\n" + //
                        "    description TEXT,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createSubscriptionTracking = "CREATE TABLE subscription_trackings (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    user_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (user_id) REFERENCES users(id),\n" + //
                        "    subscription_payment_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (subscription_payment_id) REFERENCES subscription_payments(id),\n" + //
                        "    amount_paid DECIMAL(15, 2) NOT NULL DEFAULT 0.00 CHECK (amount_paid >= 0),\n" + //
                        "    description TEXT,\n" + //
                        "    status ENUM('ACTIVE', 'EXPIRED', 'CANCALED', 'PAUSED') NOT NULL,\n" + //
                        "    auto_renew TINYINT(1) NOT NULL,\n" + //
                        "    shop_limit INT NOT NULL CHECK (shop_limit >= 1),\n" + //
                        "    user_limit INT NOT NULL CHECK (user_limit >= 1),\n" + //
                        "    current_shop_count INT NOT NULL CHECK (current_shop_count >= 0),\n" + //
                        "    start_date DATETIME NOT NULL,\n" + //
                        "    end_date DATETIME NOT NULL,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createShop = "CREATE TABLE shops (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    subscription_tracking_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (subscription_tracking_id) REFERENCES subscription_trackings(id),\n" + //
                        "    name VARCHAR(255) NOT NULL,\n" + //
                        "    description TEXT,\n" + //
                        "    address VARCHAR(255),\n" + //
                        "    phone VARCHAR(255),\n" + //
                        "    email VARCHAR(255),\n" + //
                        "    website VARCHAR(255),\n" + //
                        "    logo_image_path VARCHAR(255) UNIQUE,\n" + //
                        "    is_active TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createGallery = "CREATE TABLE galleries (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    related_id BIGINT NOT NULL,\n" + //
                        "    title VARCHAR(255) NOT NULL,\n" + //
                        "    description TEXT,\n" + //
                        "    original_main_image_file_name VARCHAR(255),\n" + //
                        "    image_path VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createMenu = "CREATE TABLE menus (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    title VARCHAR(255) NOT NULL,\n" + //
                        "    url VARCHAR(255),\n" + //
                        "    icon VARCHAR(255),\n" + //
                        "    role_id BIGINT,\n" + //
                        "    FOREIGN KEY (role_id) REFERENCES roles(id),\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL,\n" + //
                        "    UNIQUE (title, url)\n" + //
                        ");";

        public static String createBrand = "CREATE OR REPLACE TABLE brands (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(255) NOT NULL,\n" + //
                        "    description TEXT,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createShopBrand = "CREATE TABLE shop_brands (\n" + //
                        "    brand_id BIGINT NOT NULL,\n" + //
                        "    shop_id BIGINT NOT NULL,\n" + //
                        "    PRIMARY KEY (brand_id, shop_id),\n" + //
                        "    FOREIGN KEY (brand_id) REFERENCES brands(id) ON DELETE CASCADE,\n" + //
                        "    FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE CASCADE\n" + //
                        ");";

        public static String createCategory = "CREATE OR REPLACE TABLE categories (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(255) NOT NULL,\n" + //
                        "    description TEXT,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createShopCategory = "CREATE TABLE shop_categories (\n" + //
                        "    category_id BIGINT NOT NULL,\n" + //
                        "    shop_id BIGINT NOT NULL,\n" + //
                        "    PRIMARY KEY (category_id, shop_id),\n" + //
                        "    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,\n" + //
                        "    FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE CASCADE\n" + //
                        ");";

        public static String createType = "CREATE OR REPLACE TABLE types (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(255) NOT NULL,\n" + //
                        "    description TEXT,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createShopType = "CREATE TABLE shop_types (\n" + //
                        "    type_id BIGINT NOT NULL,\n" + //
                        "    shop_id BIGINT NOT NULL,\n" + //
                        "    PRIMARY KEY (type_id, shop_id),\n" + //
                        "    FOREIGN KEY (type_id) REFERENCES types(id) ON DELETE CASCADE,\n" + //
                        "    FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE CASCADE\n" + //
                        ");";

        public static String createSize = "CREATE TABLE sizes (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(255) NOT NULL,\n" + //
                        "    description TEXT,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createShopSize = "CREATE TABLE shop_sizes (\n" + //
                        "    size_id BIGINT NOT NULL,\n" + //
                        "    shop_id BIGINT NOT NULL,\n" + //
                        "    PRIMARY KEY (size_id, shop_id),\n" + //
                        "    FOREIGN KEY (size_id) REFERENCES sizes(id) ON DELETE CASCADE,\n" + //
                        "    FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE CASCADE\n" + //
                        ");";

        public static String createProduct = "CREATE TABLE products (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(255) NOT NULL,\n" + //
                        "    original_main_image_file_name VARCHAR(255),\n" + //
                        "    main_image_path VARCHAR(255) UNIQUE,\n" + //
                        "    description TEXT,\n" + //
                        "    category_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (category_id) REFERENCES categories(id),\n" + //
                        "    type_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (type_id) REFERENCES types(id),\n" + //
                        "    brand_id BIGINT,\n" + //
                        "    FOREIGN KEY (brand_id) REFERENCES brands(id),\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createShopProduct = "CREATE TABLE shop_products (\n" + //
                        "    product_id BIGINT NOT NULL,\n" + //
                        "    shop_id BIGINT NOT NULL,\n" + //
                        "    PRIMARY KEY (product_id, shop_id),\n" + //
                        "    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,\n" + //
                        "    FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE CASCADE\n" + //
                        ");";

        public static String createProductStock = "CREATE TABLE product_stocks (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    price DECIMAL(15,2) NOT NULL DEFAULT 0.00,\n" + //
                        "    quantity INT NOT NULL DEFAULT 0,\n" + //
                        "    description TEXT,\n" + //
                        "    product_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (product_id) REFERENCES products(id),\n" + //
                        "    currency_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (currency_id) REFERENCES currencies(id),\n" + //
                        "    size_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (size_id) REFERENCES sizes(id),\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createOrder = "CREATE TABLE orders (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    order_ref VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    total_price DECIMAL(15,2) NOT NULL,\n" + //
                        "    total_price_with_vat DECIMAL(15,2),\n" + //
                        "    description TEXT,\n" + //
                        "    status ENUM('PENDING', 'SUCCESS', 'FAILED', 'DEFERRED') NOT NULL,\n" + //
                        "    payment_type ENUM('CASH', 'CREDIT_CARD', 'BANK_TRANSFER'),\n" + //
                        "    received_amount DECIMAL(15,2),\n" + //
                        "    operated_at DATETIME,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    operated_id BIGINT,\n" + //
                        "    FOREIGN KEY (operated_id) REFERENCES users(id),\n" + //
                        "    customer_id BIGINT,\n" + //
                        "    FOREIGN KEY (customer_id) REFERENCES users(id),\n" + //
                        "    vat_id BIGINT,\n" + //
                        "    FOREIGN KEY (vat_id) REFERENCES vats(id),\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createOrderDetails = "CREATE TABLE order_details (\n" + //
                        "    order_id BIGINT NOT NULL,\n" + //
                        "    product_stock_id BIGINT NOT NULL,\n" + //
                        "    quantity INT NOT NULL,\n" + //
                        "    latest_stock INT NOT NULL,\n" + //
                        "    price DECIMAL(15,2) NOT NULL,\n" + //
                        "    PRIMARY KEY (order_id, product_stock_id),\n" + //
                        "    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,\n" + //
                        "    FOREIGN KEY (product_stock_id) REFERENCES product_stocks(id) ON DELETE CASCADE\n" + //
                        ");";

        public static String createVat = "CREATE TABLE vats (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    rate DECIMAL(5,2) NOT NULL,\n" + //
                        "    description TEXT,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";
}

// CHECK (amount >= 0)