package com.bp.api.helpers.query;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.bp.api.builders.QueryBuilder;

public class DataQueryFilter {
    public Map<String, Object> parameterList = new LinkedHashMap<>();

    public void filter(List<DataFilter> filters, QueryBuilder builder) {
        for (int i = 0; i < filters.size(); i++) {
            final int index = i;
            DataFilter filter = filters.get(i);
            filter.getValue().ifPresent(value -> {
                Object valString = value;
                List<?> alterValue = filter.getAlterValue();
                String resultColumn = filter.getColumn();
                String resultValue = "?";

                List<DataFilter> onlyDataFilters = filters.stream()
                        .filter(v -> v.getDataTypeFilter().equals(DataTypeFilter.FILTER)).toList();

                String speratorCondition = index < onlyDataFilters.size() - 1
                        ? String.format(" %s ", filter.seperatorFilter)
                        : "";

                if (filter.dataFormatTypeFilter != null) {
                    switch (filter.dataFormatTypeFilter) {
                        case DATETIME:
                            resultValue = "STR_TO_DATE('?', '%d/%m/%Y %H:%i:%s')";
                            break;
                        case DATE:
                            resultValue = "STR_TO_DATE('?', '%d/%m/%Y')";
                            break;
                        case TIME:
                            resultValue = "STR_TO_DATE('?', '%H:%i:%s')";
                            break;
                        case STRING:
                            resultValue = "'" + resultValue + "'";
                            break;
                        default:
                            break;
                    }
                }

                if (valString != null) {
                    switch (filter.dataTypeFilter) {
                        case FILTER:
                            switch (filter.dataOperatorTypeFilter) {
                                case CUSTOM:
                                    builder.where(
                                            String.format("%s%s", valString, speratorCondition));
                                    for (int j = 0; j < alterValue.size(); j++) {
                                        parameterList.put(filter.getId() + " " + j, alterValue.get(j));
                                    }
                                    break;
                                case ANY:
                                    builder.where(
                                            String.format("%s%s", valString, speratorCondition));
                                    break;
                                case EQUAL:
                                case NOT_EQUAL:
                                    builder.where(
                                            String.format("%s %s %s%s", resultColumn,
                                                    filter.dataOperatorTypeFilter == DataOperatorTypeFilter.EQUAL ? "="
                                                            : "!=",
                                                    resultValue,
                                                    speratorCondition));
                                    parameterList.put(filter.getId(), valString);
                                    break;
                                case LIKE:
                                case NOT_LIKE:
                                    builder.where(
                                            String.format("%s %s %s%s", resultColumn,
                                                    filter.dataOperatorTypeFilter == DataOperatorTypeFilter.LIKE
                                                            ? "LIKE"
                                                            : "NOT LIKE",
                                                    resultValue,
                                                    speratorCondition));
                                    parameterList.put(filter.getId(), "%" + valString + "%");
                                    break;
                                case IN: {
                                    String[] arrValue = ((String) valString).split(",");
                                    if (arrValue.length >= 1) {
                                        builder.where(
                                                String.format(
                                                        "%s IN (%s)%s", resultColumn,
                                                        String.join(", ",
                                                                Arrays.asList(arrValue).stream().map(v -> "?")
                                                                        .collect(Collectors.toList())),
                                                        speratorCondition));
                                        for (int j = 0; j < arrValue.length; j++) {
                                            parameterList.put(filter.getId() + " " + j, arrValue[j]);
                                        }
                                    }
                                }
                                    break;
                                case BETWEEN: {
                                    String[] arrValue = ((String) valString).split(",");
                                    if (arrValue.length == 2) {
                                        builder.where(String.format(
                                                "%s BETWEEN %s AND %s%s",
                                                resultColumn, resultValue, resultValue, speratorCondition));
                                        parameterList.put(filter.getId() + "start", arrValue[0]);
                                        parameterList.put(filter.getId() + "end", arrValue[1]);
                                    }
                                }
                                    break;
                                default:
                                    break;
                            }
                        case SORT:
                            if (value.equals("asc")) {
                                builder.orderBy(filter.getColumn() + " ASC");
                            }
                            if (value.equals("desc")) {
                                builder.orderBy(filter.getColumn() + " DESC");
                            }
                            break;
                        case LIMIT:
                            builder.limit(Integer.parseInt(((String) valString)));
                            break;
                        case OFFSET:
                            builder.offset(Integer.parseInt(((String) valString)));
                            break;
                        default:
                            break;
                    }
                }
            });

        }
    }
}
