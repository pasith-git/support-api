package com.pinpype.batman.helpers.query;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.pinpype.batman.builders.QueryBuilder;

public class DataFilterQuery {
    public Map<String, Object> parameterList = new HashMap<>();

    public void filter(List<DataFilter> filters, QueryBuilder builder) {
        for (int i = 0; i < filters.size(); i++) {
            final int index = i;
            DataFilter filter = filters.get(i);
            filter.getValue().ifPresent(value -> {
                Object valString = value;
                String resultColumn = filter.getColumn();
                List<DataFilter> whereFilters = filters.stream()
                        .filter(data -> data.dataTypeFilter.name().equals(DataTypeFilter.FILTER.name()))
                        .collect(Collectors.toList());
                String speratorCondition = whereFilters.size() > 1 && index != whereFilters.size() - 1
                        ? String.format(" %s ", filter.seperatorFilter)
                        : "";

                if (filter.dataFormatTypeFilter != null) {
                    switch (filter.dataFormatTypeFilter) {
                        case DATE:
                            resultColumn = "DATE(" + resultColumn + ")";
                            break;
                        case TIME:
                            resultColumn = "TIME(" + resultColumn + ")";
                            break;
                        default:
                            break;
                    }
                }

                if (valString != null) {
                    switch (filter.dataTypeFilter) {
                        case FILTER:
                            switch (filter.dataOperatorTypeFilter) {
                                case ANY:
                                    builder.where(
                                            String.format("%s%s", valString, speratorCondition));
                                    break;
                                case EQUAL:
                                case NOT_EQUAL:
                                    builder.where(
                                            String.format("%s %s ?%s", resultColumn,
                                                    filter.dataOperatorTypeFilter == DataOperatorTypeFilter.EQUAL ? "="
                                                            : "!=",
                                                    speratorCondition));
                                    parameterList.put(filter.getId(), valString);
                                    break;
                                case LIKE:
                                case NOT_LIKE:
                                    builder.where(
                                            String.format("%s %s ?%s", resultColumn,
                                                    filter.dataOperatorTypeFilter == DataOperatorTypeFilter.LIKE
                                                            ? "LIKE"
                                                            : "NOT LIKE",
                                                    speratorCondition));
                                    parameterList.put(filter.getId(), "%" + valString + "%");
                                    break;
                                case IN: {
                                    String[] arrValue = ((String) valString).split(",");
                                    if (arrValue.length >= 1) {
                                        builder.where(
                                                String.format(
                                                        "%s IN (?)%s", String.join(", ", resultColumn),
                                                        speratorCondition));
                                        for (int j = 0; j < arrValue.length; j++) {
                                            parameterList.put(filter.getId() + "_" + j, arrValue[j]);
                                        }
                                    }
                                }
                                    break;
                                case BETWEEN: {
                                    String[] arrValue = ((String) valString).split(",");
                                    if (arrValue.length == 2) {
                                        builder.where(String.format(
                                                "%s >= ? AND %s <= ?",
                                                filter.getColumn(), filter.getId() + "start",
                                                filter.getColumn(), filter.getId() + "end"), speratorCondition);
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
