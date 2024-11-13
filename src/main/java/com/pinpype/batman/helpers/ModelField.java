package com.pinpype.batman.helpers;

public class ModelField {
        public static final String[] coreRequestFields = { "service_code", "xref", "request", "response",
                        "http_code", "http_desc", "resp_time",
                        "date_log", "server_ip" };

        public static final String[] userFields = { "id", "username", "email", "is_active", "profile_image_path",
                        "is_deleted", "last_login", "created_at", "updated_at" };

        public static final String[] roleFields = { "id", "name", "description",
                        "is_deleted", "created_at", "updated_at" };

        public static final String[] sessionFields = { "id", "auth_token", "auth_token_expiry",
                        "refresh_token", "refresh_token_expiry", "ip_address", "user_agent", "user_id", "created_at",
                        "updated_at" };

        public static final String[] walletFields = { "id", "amount", "is_active", "is_deleted",
                        "name", "ref_number", "user_id", "created_at",
                        "updated_at" };

        public static final String[] walletTransactionFields = { "id", "wallet_id", "transaction_type", "amount",
                        "description", "created_at",
                        "updated_at" };

        public static final String[] subscriptionPlanFields = { "id", "name", "price", "duration_in_days",
                        "description", "shop_limit", "created_at",
                        "updated_at" };

        public static final String[] subscriptionPaymentFields = { "id", "user_id", "subscription_plan_id",
                        "amount_paid",
                        "status", "description", "created_at",
                        "updated_at" };

        public static final String[] subscriptionTrackingFields = { "id", "user_id", "subscription_payment_id",
                        "amount_paid",
                        "status", "description", "start_date", "end_date", "auto_renew", "shop_limit",
                        "current_shop_count", "created_at",
                        "updated_at" };

        public static final String[] shopFields = { "id", "subscription_tracking_id", "name",
                        "description",
                        "address", "phone", "email", "website", "logo_image_path", "is_active",
                        "created_at",
                        "updated_at" };

        public static final String[] galleryFields = { "id", "related_id", "title", "description", "image_path",
                        "created_at",
                        "updated_at" };

        public static final String[] menuFields = { "id", "title", "url",
                        "icon",
                        "role_id", "created_at",
                        "updated_at" };
}
