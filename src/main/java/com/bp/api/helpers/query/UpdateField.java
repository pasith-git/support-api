package com.bp.api.helpers.query;

public class UpdateField {
    private final Object value;
    private final boolean shouldUpdate;

    public UpdateField(Object value, boolean shouldUpdate) {
        this.value = value;
        this.shouldUpdate = shouldUpdate;
    }

    public Object getValue() {
        return value;
    }

    public boolean isShouldUpdate() {
        return shouldUpdate;
    }

    public static UpdateField of(Object value) {
        return new UpdateField(value, true);
    }

    public static UpdateField ignore() {
        return new UpdateField(null, false);
    }
}
