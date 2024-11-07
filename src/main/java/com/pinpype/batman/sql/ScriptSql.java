package com.pinpype.batman.sql;

public class ScriptSql {
    public static String createUserTable = "CREATE TABLE users (\n" + //
            "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
            "    username VARCHAR(50) NOT NULL UNIQUE,\n" + //
            "    email VARCHAR(255) NOT NULL UNIQUE,\n" + //
            "    password VARCHAR(255) NOT NULL,\n" + //
            "    is_active TINYINT(1) NOT NULL,\n" + //
            "    is_deleted TINYINT(1) NOT NULL,\n" + //
            "    last_login DATETIME NULL,\n" + //
            "    created_at DATETIME NOT NULL,\n" + //
            "    updated_at DATETIME NOT NULL\n" + //
            ");";

    public static String createRoleTable = "CREATE TABLE roles (\n" + //
            "    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" + //
            "    name VARCHAR(50) NOT NULL UNIQUE,\n" + //
            "    description TEXT,\n" + //
            "    is_deleted TINYINT(1) NOT NULL,\n" + //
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
            ");";
   ;
}
