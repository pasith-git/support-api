package com.bp.billWeb.sql;

public class ScriptSql {
        public static String createUserTable = "CREATE TABLE tb_user (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    username VARCHAR(50) NOT NULL UNIQUE,\n" + //
                        "    email VARCHAR(255) UNIQUE,\n" + //
                        "    user_id VARCHAR(10) UNIQUE,\n" + //
                        "    user_level VARCHAR(10),\n" + //
                        "    department_no VARCHAR(10),\n" + //
                        "    user_status VARCHAR(10),\n" + //
                        "    original_profile_image_name VARCHAR(255),\n" + //
                        "    profile_image_path VARCHAR(255) UNIQUE,\n" + //
                        "    password VARCHAR(255) NOT NULL,\n" + //
                        "    is_active TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    last_login DATETIME NULL,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createRoleTable = "CREATE TABLE tb_role (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    name VARCHAR(50) NOT NULL UNIQUE,\n" + //
                        "    description TEXT,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL\n" + //
                        ");";

        public static String createUserRoleTable = "CREATE TABLE tb_user_role (\n" + //
                        "    user_id BIGINT NOT NULL,\n" + //
                        "    role_id BIGINT NOT NULL,\n" + //
                        "    PRIMARY KEY (user_id, role_id),\n" + //
                        "    FOREIGN KEY (user_id) REFERENCES tb_user(id) ON DELETE CASCADE,\n" + //
                        "    FOREIGN KEY (role_id) REFERENCES tb_role(id) ON DELETE CASCADE\n" + //
                        ");";

        public static String createSessionTable = "CREATE TABLE tb_session (\n" + //
                        "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
                        "    auth_token VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    auth_token_expiry DATETIME NOT NULL,\n" + //
                        "    refresh_token VARCHAR(255) NOT NULL UNIQUE,\n" + //
                        "    refresh_token_expiry DATETIME NOT NULL,\n" + //
                        "    ip_address VARCHAR(45) NOT NULL,\n" + //
                        "    user_agent VARCHAR(255) NOT NULL,\n" + //
                        "    user_id BIGINT NOT NULL,\n" + //
                        "    FOREIGN KEY (user_id) REFERENCES tb_user(id) ON DELETE CASCADE,\n" + //
                        "    is_deleted TINYINT(1) NOT NULL DEFAULT 0,\n" + //
                        "    created_at DATETIME NOT NULL,\n" + //
                        "    updated_at DATETIME NOT NULL,\n" + //
                        "    UNIQUE (user_id, user_agent, ip_address)\n" + //
                        ");";;

        public static String createMenu = "CREATE TABLE tb_menu (\n" + //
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
}

// CHECK (amount >= 0)