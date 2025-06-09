package com.bp.api.helpers;

public class ModelField {

        public static final String[] userFields = { "id", "username", "password", "email", "is_active",
                        "profile_image_path", "original_profile_image_name", "user_id", "user_level",
                        "user_status", "department_no", "fullname", "is_reset_password",
                        "is_deleted", "last_login", "created_at", "updated_at", "is_from_bp_team", "phone_number" };

        public static final String[] roleFields = { "id", "name", "description",
                        "is_deleted", "created_at", "updated_at" };

        public static final String[] sessionFields = { "id", "auth_token", "auth_token_expiry",
                        "refresh_token", "refresh_token_expiry", "ip_address", "user_agent", "user_id", "is_deleted",
                        "created_at",
                        "updated_at" };

        public static final String[] walletFields = { "id", "amount", "is_active", "is_deleted",
                        "name", "ref_number", "user_id", "created_at",
                        "updated_at" };

        public static final String[] walletTransactionFields = { "id", "wallet_id", "transaction_type", "amount",
                        "description", "created_at",
                        "updated_at" };

        public static final String[] subscriptionPlanFields = { "id", "name", "price", "duration_in_days",
                        "description", "shop_limit", "user_limit", "created_at",
                        "updated_at" };

        public static final String[] subscriptionPaymentFields = { "id", "user_id", "subscription_plan_id",
                        "amount_paid",
                        "status", "description", "created_at",
                        "updated_at" };

        public static final String[] subscriptionTrackingFields = { "id", "user_id", "subscription_payment_id",
                        "amount_paid",
                        "status", "description", "start_date", "end_date", "auto_renew", "shop_limit", "user_limit",
                        "current_shop_count", "current_user_count", "created_at",
                        "updated_at" };

        public static final String[] shopFields = { "id", "subscription_tracking_id", "name",
                        "description",
                        "address", "phone", "email", "website", "logo_image_path", "is_active",
                        "created_at",
                        "updated_at" };

        public static final String[] galleryFields = { "id", "related_id", "title", "description", "image_path",
                        "created_at",
                        "updated_at" };

        public static final String[] menuFields = { "id", "title", "url", "order_number", "parent_id",
                        "icon", "is_active",
                        "role_id", "created_at", "is_deleted",
                        "updated_at" };

        public static final String[] categoryFields = { "id", "name", "description", "is_deleted", "created_at",
                        "updated_at" };
        public static final String[] typeFields = { "id", "name", "description", "is_deleted", "created_at",
                        "updated_at" };
        public static final String[] sizeFields = { "id", "name", "description", "is_deleted", "created_at",
                        "updated_at" };
        public static final String[] brandFields = { "id", "name", "description", "is_deleted", "created_at",
                        "updated_at" };

        public static final String[] productFields = { "id", "name", "original_main_image_file_name", "main_image_path",
                        "category_id", "type_id", "brand_id", "description", "is_deleted", "created_at",
                        "updated_at" };

        public static final String[] productStockFields = { "id", "price", "quantity", "product_id",
                        "shop_id",
                        "size_id",
                        "description", "is_deleted", "created_at",
                        "updated_at" };

        public static final String[] orderFields = { "id", "order_ref", "total_price", "description", "status",
                        "payment_type",
                        "received_amount", "operated_at", "operated_id", "is_deleted", "operated_id", "customer_id",
                        "total_price_with_vat",
                        "vat_id", "created_at",
                        "updated_at" };

        public static final String[] orderDetailFields = { "order_id", "product_stock_id", "quantity", "price",
                        "latest_stock" };

        public static final String[] vatFields = { "id", "name", "rate", "description", "is_deleted", "created_at",
                        "updated_at" };

        public static final String[] currencyFields = { "id", "name", "code", "symbol", "is_deleted", "created_at",
                        "updated_at" };

        public static final String[] partnerMappedColumnFields = { "id", "partner_name", "column_name",
                        "mapped_column_name", "column_format_type", "column_format_value" };

        public static final String[] inxTrxReqFields = { "trxno", "txtime", "res_code", "res_des", "cusid",
                        "custype",
                        "txamt" };
        public static final String[] telecomReconcile = { "trxno", "txtime", "cusid", "custype", "txamt", "pvdid",
                        "file_name", "is_matched",
                        "created_at", "updated_at",
                        "status", "description" };

        public static final String[] inxTrxReqCardBPayFields = { "TRXNO", "REFNO", "TXTIME", "MTI", "PROCODE", "PVDID",
                        "CUSID", "CUSTYPE", "SVRCAT", "ACCNO", "TXAMT", "CHGFLAG", "FCUSERID", "REQDATE", "CLIENTIP",
                        "EXTREF", "CLIENTID", "ABRT", "RES_CODE", "RES_DES", "RES_CUSNAME", "RES_BAL", "RES_DATA1",
                        "RES_FCREF", "RES_REVERT", "RES_DATE", "REVERSE_FCCREF", "REVERTED", "REQ_USER", "REQ_DATA1",
                        "REQ_DATA2", "IBSDESCRIPTION" };

        public static final String[] tbWsTxnLogFields = { "xref", "provider_code", "jrn_date",
                        "consumer_no", "consumer_name", "offset_amt", "date_log",
                        "statement_bill_no", "is_reverse" };

        public static final String[] allowedIpFields = { "ip_address" };

        public static final String[] allowedPayFields = { "service_code", "provider_code" };

        public static final String[] providerFields = { "cod_inst_id", "provider_group",
                        "acct_no", "acct_ccy", "acct_type", "connect_mode" };

        public static final String[] apiKeyFields = { "id", "key_value", "user_id", "is_deleted", "created_at",
                        "updated_at" };

        public static final String[] errorCodeFields = { "id", "error_code", "error_desc" };

        public static final String[] restApiFields = { "provider_code", "provider_group", "url", "method", "status",
                        "functions",
                        "source" };

        public static final String[] externalUserFields = { "username", "pwd", "role_id", "api_key" };

}
