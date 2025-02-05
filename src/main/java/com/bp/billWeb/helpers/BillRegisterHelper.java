package com.bp.billWeb.helpers;

public class BillRegisterHelper {
    public static <T> Object getParameterValue(T value, Object defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Boolean) {
            return (Boolean) value ? 1 : 0;
        }
        return value;
    }

    public static String getSqlString(Object value) {
        return String.format("'%s'", value);
    }

}
