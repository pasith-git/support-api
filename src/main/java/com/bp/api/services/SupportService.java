package com.bp.api.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bp.api.builders.QueryBuilder;
import com.bp.api.builders.QueryStringBuilder2;
import com.bp.api.helpers.MappingHelper;
import com.bp.api.helpers.ModelField;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataQueryFilter;
import com.bp.api.helpers.query.DataTypeFilter;
import com.bp.api.models.MappingNode;
import com.bp.api.models.QueryMode;

@Service
public class SupportService {

    @Autowired
    private RestTemplate restTemplate;

    public List<Object> getAllTbWsTxnLogs(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("l",
                qb2.includeOrExcludeColumns(ModelField.tbWsTxnLogFields, "log", includeFields,
                        excludeFields));

        String resultQuery = qb2.joinColumns(baseColumns);

        QueryBuilder queryBuilder = new QueryBuilder();

        String queryString = String.format(
                "%s",
                qb2.generateCustomColumns(ModelField.tbWsTxnLogFields, "l") + " , "
                        + qb2.generateCustomColumns(ModelField.tbServiceLogFields, "tsl"));

        queryBuilder
                .select(queryString)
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
        MappingNode logs = new MappingNode("l", null, false, "l_xref", List.of(ModelField.tbWsTxnLogFields));
        MappingNode childOfLogs = new MappingNode("tsl", "service_logs", true, "tsl_xref",
                List.of(ModelField.tbServiceLogFields));
        MappingNode childOfChildOfLogs = new MappingNode("l", "child_of_service_log", true, "l_xref",
                List.of(ModelField.tbWsTxnLogFields));
        childOfLogs.addChild(childOfChildOfLogs);
        logs.addChild(childOfLogs);

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.buildOracle11g())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                Object u = MappingHelper.mapResultSet(resultSet, logs);
                data.add(u);
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public List<Map<String, Object>> getTbServiceLogs(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("l",
                qb2.includeOrExcludeColumns(ModelField.tbServiceLogFields, "log", includeFields,
                        excludeFields));

        String resultQuery = qb2.joinColumns(baseColumns);

        QueryBuilder queryBuilder = new QueryBuilder();

        String queryString = String.format(
                "%s",
                qb2.generateCustomColumns(ModelField.tbServiceLogFields, "l"));

        queryBuilder
                .select(queryString)
                .from("BPAY_WEB.TB_SERVICE_LOG l");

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

        List<Map<String, Object>> data = new ArrayList<>();
        MappingNode logs = new MappingNode("l", null, false, "l_xref", List.of(ModelField.tbServiceLogFields));
        /*
         * MappingNode childOfLogs = new MappingNode("twtl", "tb_ws_txn_logs", false,
         * "twtl_xref",
         * List.of(ModelField.tbWsTxnLogFields));
         * logs.addChild(childOfLogs);
         */

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.buildOracle11g())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                data = MappingHelper.mapResultSet(resultSet, logs);
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public List<Map<String, Object>> getTbProviders(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("p",
                qb2.includeOrExcludeColumns(ModelField.providerFields, "p", includeFields,
                        excludeFields));

        String resultQuery = qb2.joinColumns(baseColumns);

        QueryBuilder queryBuilder = new QueryBuilder();

        String queryString = String.format(
                "%s",
                qb2.generateCustomColumns(ModelField.providerFields, "p"));

        queryBuilder
                .select(queryString)
                .from("BPDB.TB_PROVIDERS p");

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

        List<Map<String, Object>> data = new ArrayList<>();
        MappingNode logs = new MappingNode("p", null, true, "p_cod_inst_id", List.of(ModelField.providerFields));
        /*
         * MappingNode childOfLogs = new MappingNode("twtl", "tb_ws_txn_logs", false,
         * "twtl_xref",
         * List.of(ModelField.tbWsTxnLogFields));
         * logs.addChild(childOfLogs);
         */

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.buildOracle11g())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                data = MappingHelper.mapResultSet(resultSet, logs);
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public List<Map<String, Object>> getTbProviderAccMappings(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("p",
                qb2.includeOrExcludeColumns(ModelField.providerAccMappingFields, "p", includeFields,
                        excludeFields));

        String resultQuery = qb2.joinColumns(baseColumns);

        QueryBuilder queryBuilder = new QueryBuilder();

        String queryString = String.format(
                "%s",
                qb2.generateCustomColumns(ModelField.providerAccMappingFields, "p"));

        queryBuilder
                .select(queryString)
                .from("BPAY_WEB.TB_PROVIDER_ACC_MAPPING p");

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

        List<Map<String, Object>> data = new ArrayList<>();
        MappingNode logs = new MappingNode("p", null, true, null,
                List.of(ModelField.providerAccMappingFields));

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.buildOracle11g())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                data = MappingHelper.mapResultSet(resultSet, logs);
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public List<Map<String, Object>> getTblEdlServer(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("l",
                qb2.includeOrExcludeColumns(ModelField.tbServiceLogFields, "log", includeFields,
                        excludeFields));

        String resultQuery = qb2.joinColumns(baseColumns);

        QueryBuilder queryBuilder = new QueryBuilder();

        String queryString = String.format(
                "%s",
                qb2.generateCustomColumns(ModelField.tblEdlServiceFields, "l"));

        queryBuilder
                .select(queryString)
                .from("BPDB.TBL_EDL_SERVER l");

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

        List<Map<String, Object>> data = new ArrayList<>();
        MappingNode logs = new MappingNode("l", null, true, "l_provider_code",
                List.of(ModelField.tblEdlServiceFields));

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.buildOracle11g())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                data = MappingHelper.mapResultSet(resultSet, logs);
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

    public Long getCustomCount(Connection connection, String tableName, List<DataFilter> dataFilters) throws Exception {

        dataFilters.removeIf(
                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format(
                        "COUNT(*)"))
                .from(String.format("%s", tableName));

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

    public Map<String, Object> inquiryBalance(String accountNo, String ccy)
            throws Exception {

        String authToken = null;

        {
            try {

                String url = "http://10.0.2.184:8080/FileUploadApi/authenticate";

                Map<String, Object> inquiry3rdDto = new HashMap<>();
                inquiry3rdDto.put("username", "BCEL2462");
                inquiry3rdDto.put("password", "BILL@2642");

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                        new HttpEntity<>(inquiry3rdDto, headers),
                        new ParameterizedTypeReference<Map<String, Object>>() {
                        });
                Map<String, Object> body = responseEntity.getBody();

                authToken = (String) body.getOrDefault("token", "");

            } catch (Exception e) {
                throw e;
            }

        }

        try {

            String url = "http://10.0.2.184:8080/FileUploadApi/api/InquiryBalanceIbs";

            Map<String, Object> inquiry3rdDto = new HashMap<>();
            inquiry3rdDto.put("accNo", accountNo);
            inquiry3rdDto.put("cCy", ccy);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(authToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(inquiry3rdDto, headers), new ParameterizedTypeReference<Map<String, Object>>() {
                    });
            Map<String, Object> body = responseEntity.getBody();

            return body;

        } catch (Exception e) {
            throw e;
        }

    }

    public List<Map<String, Object>> getCustomQuery(Connection connection, String tableName, String query,
            MappingNode mappingNode,
            List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {

        QueryBuilder queryBuilder = new QueryBuilder();

        String queryString = query;

        queryBuilder
                .select(queryString)
                .from(tableName);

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

        List<Map<String, Object>> data = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(queryBuilder.buildOracle11g())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                data = MappingHelper.mapResultSet(resultSet, mappingNode);
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

}
