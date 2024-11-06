package com.pinpype.batman.builders;

import java.util.List;
import java.util.ArrayList;

public class QueryBuilder {
    private String selectClauses;
    public List<String> whereClauses;
    private List<String> orderByClauses;
    private List<String> groupByClauses;
    private List<String> joinClauses;
    private String tableName;
    private String offset;
    private String limit;

    public QueryBuilder() {
        this.selectClauses = null;
        this.whereClauses = new ArrayList<String>();
        this.orderByClauses = new ArrayList<String>();
        this.groupByClauses = new ArrayList<String>();
        this.joinClauses = new ArrayList<String>();
        this.tableName = null;
        this.offset = null;
        this.limit = null;
    }

    public void setLimit(String limit) {
        this.limit = limit;
    }

    public void setOffet(String offset) {
        this.offset = offset;
    }

    public void setOrderByClauses(List<String> orderByCauses) {
        this.orderByClauses = orderByCauses;
    }

    public QueryBuilder select(String column) {
        this.selectClauses = column;
        return this;
    }

    public QueryBuilder from(String tableName) {
        this.tableName = tableName;
        return this;
    }

    public QueryBuilder where(String... conditions) {
        for (String condition : conditions) {
            this.whereClauses.add(condition);
        }
        return this;
    }

    public QueryBuilder join(String... conditions) {
        for (String condition : conditions) {
            this.joinClauses.add(condition);
        }
        return this;
    }

    public QueryBuilder orderBy(String... columns) {
        for (String column : columns) {
            this.orderByClauses.add(column);
        }
        return this;
    }

    public QueryBuilder groupBy(String... columns) {
        for (String column : columns) {
            this.groupByClauses.add(column);
        }
        return this;
    }

    public QueryBuilder limit(int limit) {
        this.limit = String.valueOf(limit);
        return this;
    }

    public QueryBuilder offset(int offset) {
        this.offset = String.valueOf(offset);
        return this;
    }

    public String build() {
        if (this.tableName == null) {
            throw new IllegalStateException("Table name is required.");
        }

        String selectClauseStr = this.selectClauses != null ? this.selectClauses : "";

        String tableName = this.tableName;

        String whereClauseStr = this.whereClauses.size() > 0 ? " WHERE " + String.join(" ", this.whereClauses) + " "
                : "";

        String joinClauseStr = this.joinClauses.size() > 0 ? " " + String.join(" ", this.joinClauses) + " " : "";

        String limitStr = this.limit != null ? " LIMIT " + this.limit : "";

        String offsetStr = this.offset != null ? " OFFSET " + this.offset : "";

        String orderByClauseStr = this.orderByClauses.size() > 0 ? " ORDER BY " + String.join(", ", this.orderByClauses)
                : "";

        String groupByClauseStr = this.groupByClauses.size() > 0 ? " GROUP BY " + String.join(" ", this.groupByClauses)
                : "";

        String queryResult = String.format("SELECT %s FROM %s%s%s%s%s%s%s", selectClauseStr, tableName, joinClauseStr,
                whereClauseStr,
                groupByClauseStr, orderByClauseStr, limitStr, offsetStr).trim().replaceAll(" +", " ");

        System.out.println("======================");
        System.out.println("======================");
        System.out.println(queryResult);
        System.out.println("======================");
        System.out.println("======================");

        return queryResult;
    }
}
