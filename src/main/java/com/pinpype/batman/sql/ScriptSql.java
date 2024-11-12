package com.pinpype.batman.sql;

public class ScriptSql {
        public static String createUserTable = "CREATE TABLE users (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    username VARCHAR(50) NOT NULL UNIQUE,\n" + //
                        "    email VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    password VARCHAR(255) NOT NULL,\n" + //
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

        public static String createSubscriptionPlan = "CREATE TABLE subscription_plans (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(50) NOT NULL,\n" + //
                        "    price DECIMAL(15,2) NOT NULL CHECK (price >= 0),\n" + //
                        "    description TEXT,\n" + //
                        "    duration_in_days INT NOT NULL,\n" + // 30 days and 365 days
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
                        "    start_date DATETIME NOT NULL,\n" + //
                        "    end_date DATETIME NOT NULL,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

}

// CHECK (amount >= 0)