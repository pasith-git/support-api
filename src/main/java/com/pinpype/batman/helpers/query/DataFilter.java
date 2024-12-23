package com.pinpype.batman.helpers.query;

import java.util.List;
import java.util.Optional;

import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DataFilter {
    public String id;
    public String column;
    public SeperatorFilter seperatorFilter;
    public DataTypeFilter dataTypeFilter = DataTypeFilter.FILTER;
    public DataOperatorTypeFilter dataOperatorTypeFilter;
    public DataFormatTypeFilter dataFormatTypeFilter;
    public Optional<?> value;
    public List<?> alterValue;

    public DataFilter(String id, String column, DataTypeFilter dataTypeFilter,
            DataOperatorTypeFilter dataOperatorTypeFilter, DataFormatTypeFilter dataFormatTypeFilter,
            Optional<?> value) {
        this.id = id;
        this.column = column;
        this.dataTypeFilter = dataTypeFilter;
        this.dataOperatorTypeFilter = dataOperatorTypeFilter;
        this.dataFormatTypeFilter = dataFormatTypeFilter;
        this.value = value;
        this.seperatorFilter = SeperatorFilter.AND;
    }

    public DataFilter(String id, String column, DataTypeFilter dataTypeFilter,
            DataOperatorTypeFilter dataOperatorTypeFilter, DataFormatTypeFilter dataFormatTypeFilter,
            SeperatorFilter seperatorFilter,
            Optional<?> value) {
        this.id = id;
        this.column = column;
        this.dataTypeFilter = dataTypeFilter;
        this.dataOperatorTypeFilter = dataOperatorTypeFilter;
        this.dataFormatTypeFilter = dataFormatTypeFilter;
        this.value = value;

        this.seperatorFilter = seperatorFilter;
    }

    public DataFilter(String id, String column, DataTypeFilter dataTypeFilter, Optional<?> value) {
        this.id = id;
        this.column = column;
        this.dataTypeFilter = dataTypeFilter;
        this.value = value;
        this.seperatorFilter = SeperatorFilter.AND;
    }

    public DataFilter(String id, String column, DataOperatorTypeFilter dataOperatorTypeFilter, Optional<?> value,
            List<?> alterValue) {
        this.id = id;
        this.column = column;
        this.dataOperatorTypeFilter = dataOperatorTypeFilter;
        this.value = value;
        this.alterValue = alterValue;
        this.seperatorFilter = SeperatorFilter.AND;
    }

    public DataFilter(String id, String column, DataOperatorTypeFilter dataOperatorTypeFilter,
            SeperatorFilter seperatorFilter,
            Optional<?> value, List<?> alterValue) {
        this.id = id;
        this.column = column;
        this.dataOperatorTypeFilter = dataOperatorTypeFilter;
        this.value = value;
        this.alterValue = alterValue;
        this.seperatorFilter = seperatorFilter;
    }

}
