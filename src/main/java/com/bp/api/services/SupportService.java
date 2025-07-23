package com.bp.api.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bp.api.builders.QueryBuilder;
import com.bp.api.builders.QueryStringBuilder;
import com.bp.api.builders.QueryStringBuilder2;
import com.bp.api.helpers.MappingHelper;
import com.bp.api.helpers.ModelField;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataQueryFilter;
import com.bp.api.helpers.query.DataTypeFilter;
import com.bp.api.models.MappingNode;
import com.bp.api.models.QueryMode;
import com.fasterxml.jackson.databind.ObjectMapper;

import oracle.net.aso.s;

@Service
public class SupportService {
    @Autowired
    private QueryStringBuilder queryStringBuilder;

    @Autowired
    private ObjectMapper objectMapper;

    public List<Object> getAllTbWsTxnLogs(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("l",
                qb2.includeOrExcludeColumns(ModelField.tbWsTxnLogFields, "log", includeFields,
                        excludeFields));

        String resultQuery = qb2.joinColumns(baseColumns);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "%s",
                        "l.xref as l_xref, l.provider_code as l_provider_code, tsl.action as tsl_action, tsl.xref as tsl_xref"))
                .join("LEFT JOIN BILLAPP.TB_SERVICE_LOG tsl ON tsl.xref = l.xref")
                .from("BILLAPP.TB_WS_TXN_LOG l");

        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        switch (queryMode) {
            case SPECIFIC: {
                ;
            }
                break;
            case ALL: {

            }
                break;
        }

        dataQueryFilter.filter(dataFilters, queryBuilder);

        List<Object> data = new ArrayList<>();
        MappingNode root = new MappingNode("l", null, false, "l_xref", List.of("xref", "provider_code"));
        MappingNode child = new MappingNode("tsl", "service_logs", true, "tsl_xref", List.of("action"));
        root.addChild(child);

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.buildOracle11g())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                Object u = MappingHelper.mapResultSet(resultSet, root);
                data.add(u);
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public Long getCount(Connection connection, List<DataFilter> dataFilters) throws Exception {

        dataFilters.removeIf(
                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(DISTINCT l.XREF)"))
                .from("BILLAPP.TB_WS_TXN_LOG l");

        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        dataQueryFilter.filter(dataFilters, queryBuilder);

        Long data = 0L;

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.buildOracle11g())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    data = resultSet.getLong(1);
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }
        return data;
    }

}
