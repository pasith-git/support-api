package com.bp.billWeb.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.bp.billWeb.builders.QueryBuilder;
import com.bp.billWeb.builders.QueryStringBuilder2;
import com.bp.billWeb.configs.BillPropertiesConfig;
import com.bp.billWeb.dto.bill.DownloadTelecomZip;
import com.bp.billWeb.dto.billReconcile.CheckIncorrectDataDto;
import com.bp.billWeb.dto.billReconcile.CheckTelecomDataDto;
import com.bp.billWeb.dto.billReconcile.CheckTelecomPendingDataDto;
import com.bp.billWeb.dto.billReconcile.CheckUploadedFileDto;
import com.bp.billWeb.dto.billReconcile.MarkTelecomDto;
import com.bp.billWeb.helpers.ModelField;
import com.bp.billWeb.helpers.StringHelper;
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataQueryFilter;
import com.bp.billWeb.helpers.query.JsonHelper;
import com.bp.billWeb.models.QueryMode;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class BillService {
    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BillPropertiesConfig billPropertiesConfig;

    @Autowired
    private ObjectMapper objectMapper;

    public List<Map<String, Object>> getTelecomReconciles(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("ttr",
                qb2.includeOrExcludeColumns(ModelField.telecomReconcile, "telecom_reconcile",
                        includeFields, excludeFields));

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = qb2.joinColumns(baseColumns);

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .from("tb_telecom_reconcile ttr");
        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        dataQueryFilter.filter(dataFilters, queryBuilder);

        String queryBuilderStr = StringHelper.replaceQuestionMarks(queryBuilder.build(),
                dataQueryFilter.parameterList.entrySet().stream().map(Map.Entry::getValue)
                        .collect(Collectors.toList()));

        try (PreparedStatement ps = connection.prepareStatement(queryBuilderStr)) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    JsonNode jsonNode = objectMapper.readTree(resultSet.getString(1));

                    JsonNode jsonResult = JsonHelper.parseNestedJsonStrings(jsonNode,
                            objectMapper);

                    Map<String, Object> item = objectMapper.readValue(
                            objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonResult),
                            new TypeReference<Map<String, Object>>() {
                            });

                    data.add(item);
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public List<Map<String, Object>> getComparedReconcile(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, String[] joins, QueryMode queryMode) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("itr",
                qb2.includeOrExcludeColumns(ModelField.inxTrxReqFields, "inx_trx_req",
                        includeFields, excludeFields));

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = qb2.joinColumns(baseColumns);

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .from("inx_trx_req itr");

        for (String join : joins) {
            queryBuilder.join(join);
        }

        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        dataQueryFilter.filter(dataFilters, queryBuilder);

        String queryBuilderStr = StringHelper.replaceQuestionMarks(queryBuilder.build(),
                dataQueryFilter.parameterList.entrySet().stream().map(Map.Entry::getValue)
                        .collect(Collectors.toList()));

        try (PreparedStatement ps = connection.prepareStatement(queryBuilderStr)) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    JsonNode jsonNode = objectMapper.readTree(resultSet.getString(1));

                    JsonNode jsonResult = JsonHelper.parseNestedJsonStrings(jsonNode,
                            objectMapper);

                    Map<String, Object> item = objectMapper.readValue(
                            objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonResult),
                            new TypeReference<Map<String, Object>>() {
                            });

                    data.add(item);
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public Long getCountComparedReconcile(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, String[] joins, QueryMode queryMode) throws Exception {

        Long data = 0L;

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("itr",
                qb2.includeOrExcludeColumns(ModelField.inxTrxReqFields, "inx_trx_req",
                        includeFields, excludeFields));

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = qb2.joinColumns(baseColumns);

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT('row', COUNT(DISTINCT itr.trxno))",
                        resultColumns))
                .from("inx_trx_req itr");

        for (String join : joins) {
            queryBuilder.join(join);
        }

        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        dataQueryFilter.filter(dataFilters, queryBuilder);

        String queryBuilderStr = StringHelper.replaceQuestionMarks(queryBuilder.build(),
                dataQueryFilter.parameterList.entrySet().stream().map(Map.Entry::getValue)
                        .collect(Collectors.toList()));

        try (PreparedStatement ps = connection.prepareStatement(queryBuilderStr)) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    JsonNode jsonNode = objectMapper.readTree(resultSet.getString(1));

                    JsonNode jsonResult = JsonHelper.parseNestedJsonStrings(jsonNode,
                            objectMapper);

                    Map<String, Object> item = objectMapper.readValue(
                            objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonResult),
                            new TypeReference<Map<String, Object>>() {
                            });

                    data = ((Integer) item.get("row")).longValue();
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public List<Map<String, Object>> getComparisonReconcile(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseColumns = qb2.getColumns("titrc",
                qb2.includeOrExcludeColumns(ModelField.inxTrxReqFields, "inx_trx_req_comparison",
                        includeFields, excludeFields));

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = qb2.joinColumns(baseColumns);

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .from("tb_inx_trx_req_comparison titrc");
        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        dataQueryFilter.filter(dataFilters, queryBuilder);

        String queryBuilderStr = StringHelper.replaceQuestionMarks(queryBuilder.build(),
                dataQueryFilter.parameterList.entrySet().stream().map(Map.Entry::getValue)
                        .collect(Collectors.toList()));

        try (PreparedStatement ps = connection.prepareStatement(queryBuilderStr)) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    JsonNode jsonNode = objectMapper.readTree(resultSet.getString(1));

                    JsonNode jsonResult = JsonHelper.parseNestedJsonStrings(jsonNode,
                            objectMapper);

                    Map<String, Object> item = objectMapper.readValue(
                            objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonResult),
                            new TypeReference<Map<String, Object>>() {
                            });

                    data.add(item);
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public List<Map<String, Object>> getPartnerMappedColumns(Connection connection, List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String basePartnerMappedColumns = qb2.getColumns("tpmc",
                qb2.includeOrExcludeColumns(ModelField.partnerMappedColumnFields, "partner_mapped_column",
                        includeFields, excludeFields));

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = qb2.joinColumns(basePartnerMappedColumns);

        queryBuilder
                .select(String.format(
                        "JSON_OBJECT(%s)",
                        resultColumns))
                .from("tb_partner_mapped_columns tpmc");
        DataQueryFilter dataQueryFilter = new DataQueryFilter();

        /*
         * switch (queryMode) {
         * case SPECIFIC: {
         * dataFilters.add(new DataFilter("femisd", "m.is_deleted",
         * DataTypeFilter.FILTER,
         * DataOperatorTypeFilter.EQUAL,
         * DataFormatTypeFilter.BOOLEAN, Optional.of(false)));
         * }
         * 
         * break;
         * 
         * default:
         * break;
         * }
         */

        dataQueryFilter.filter(dataFilters, queryBuilder);

        String queryBuilderStr = StringHelper.replaceQuestionMarks(queryBuilder.build(),
                dataQueryFilter.parameterList.entrySet().stream().map(Map.Entry::getValue)
                        .collect(Collectors.toList()));

        try (PreparedStatement ps = connection.prepareStatement(queryBuilderStr)) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataQueryFilter.parameterList.entrySet()) {
                Object value = entry.getValue();
                ps.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    JsonNode jsonNode = objectMapper.readTree(resultSet.getString(1));

                    JsonNode jsonResult = JsonHelper.parseNestedJsonStrings(jsonNode,
                            objectMapper);

                    Map<String, Object> item = objectMapper.readValue(
                            objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonResult),
                            new TypeReference<Map<String, Object>>() {
                            });

                    data.add(item);
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public Map<String, Object> downloadTelecomZip(DownloadTelecomZip inputDto)
            throws Exception {

        try {
            String urlDownloadZip = billPropertiesConfig.getBtUrl() + "/telecomservices/downloadzip";

            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_OCTET_STREAM));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("provider_code", inputDto.getProviderCode());
            requestBody.put("type", inputDto.getType());
            requestBody.put("status", inputDto.getStatus());
            requestBody.put("fdate", inputDto.getStartDate());
            requestBody.put("tdate", inputDto.getEndDate());

            ResponseEntity<byte[]> responseDataEntity = restTemplate.exchange(
                    urlDownloadZip + "?" + StringHelper.toQueryString(requestBody),
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    byte[].class);

            Map<String, Object> result = new HashMap<>();

            result.put("content", responseDataEntity.getBody());

            return result;
        } catch (Exception e) {
            throw e;
        }

    }

    public Map<String, Object> getIncorrectData(CheckIncorrectDataDto inputDto)
            throws Exception {

        try {
            String urlMistakeDate = billPropertiesConfig.getBrcUrl() + "/reconciles/mistakeDate";
            String urlTotalRecordDate = billPropertiesConfig.getBrcUrl() + "/reconciles/totalRecordsDate";

            HttpHeaders headers = new HttpHeaders();

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("fdate", inputDto.getStartDate());
            requestBody.put("provider", inputDto.getProvider());
            requestBody.put("tdate", inputDto.getEndDate());

            ResponseEntity<List<Map<String, Object>>> responseDataEntity = restTemplate.exchange(urlMistakeDate,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {
                    });

            ResponseEntity<List<Map<String, Object>>> responseTotalEntity = restTemplate.exchange(urlTotalRecordDate,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {
                    });

            List<Map<String, Object>> bodyData = responseDataEntity.getBody();
            List<Map<String, Object>> bodyTotal = responseTotalEntity.getBody();

            Map<String, Object> data = new HashMap<>();
            data.put("data", bodyData);
            data.put("total", bodyTotal);

            return data;

        } catch (Exception e) {
            throw e;
        }

    }

    public List<Map<String, Object>> getUploadedFileData(CheckUploadedFileDto inputDto)
            throws Exception {

        try {
            String urlUploadedFiles = billPropertiesConfig.getBrcUrl() + "/reconciles/filehis";

            HttpHeaders headers = new HttpHeaders();

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("fdate", inputDto.getStartDate());
            requestBody.put("provider", inputDto.getProvider());
            requestBody.put("tdate", inputDto.getEndDate());

            ResponseEntity<List<Map<String, Object>>> responseDataEntity = restTemplate.exchange(urlUploadedFiles,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {
                    });

            List<Map<String, Object>> bodyData = responseDataEntity.getBody();

            return bodyData;

        } catch (Exception e) {
            throw e;
        }

    }

    public Map<String, Object> getTelecomData(CheckTelecomDataDto inputDto)
            throws Exception {

        try {
            String urlTelecomList = billPropertiesConfig.getBrcUrl() + "/telecomservices/telecomlist";

            HttpHeaders headers = new HttpHeaders();

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("fdate", inputDto.getStartDate());
            requestBody.put("provider_code", inputDto.getProviderCode());
            requestBody.put("tdate", inputDto.getEndDate());
            requestBody.put("status", inputDto.getStatus());
            requestBody.put("type", inputDto.getType());

            ResponseEntity<Map<String, Object>> responseDataEntity = restTemplate.exchange(urlTelecomList,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            Map<String, Object> bodyData = responseDataEntity.getBody();

            return bodyData;

        } catch (Exception e) {
            throw e;
        }

    }

    public Map<String, Object> markTelecomAsRefund(MarkTelecomDto[] inputDto)
            throws Exception {

        try {
            String urlTelecomList = billPropertiesConfig.getBrcUrl() + "/reconciles/billrpts/refund";

            HttpHeaders headers = new HttpHeaders();

            List<Map<String, Object>> requestBody = new ArrayList<>();
            for (MarkTelecomDto dto : inputDto) {
                Map<String, Object> res = new HashMap<>();
                res.put("name", dto.getProviderCode());
                res.put("value", dto.getTrxNo());
                requestBody.add(res);
            }

            ResponseEntity<Map<String, Object>> responseDataEntity = restTemplate.exchange(urlTelecomList,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            Map<String, Object> bodyData = responseDataEntity.getBody();

            return bodyData;

        } catch (Exception e) {
            throw e;
        }

    }

    public Map<String, Object> markTelecomAsSuccess(MarkTelecomDto[] inputDto)
            throws Exception {

        try {
            String urlTelecomList = billPropertiesConfig.getBrcUrl() + "/reconciles/billrpts/success";

            HttpHeaders headers = new HttpHeaders();

            List<Map<String, Object>> requestBody = new ArrayList<>();
            for (MarkTelecomDto dto : inputDto) {
                Map<String, Object> res = new HashMap<>();
                res.put("name", dto.getProviderCode());
                res.put("value", dto.getTrxNo());
                requestBody.add(res);
            }

            ResponseEntity<Map<String, Object>> responseDataEntity = restTemplate.exchange(urlTelecomList,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            Map<String, Object> bodyData = responseDataEntity.getBody();

            return bodyData;

        } catch (Exception e) {
            throw e;
        }

    }

    public Map<String, Object> getTelecomPendingData(CheckTelecomPendingDataDto inputDto)
            throws Exception {

        try {
            String urlTelecomList = billPropertiesConfig.getBrcUrl() + "/billrpts/notrespond";

            HttpHeaders headers = new HttpHeaders();

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("provider", inputDto.getProviderCode());

            ResponseEntity<Map<String, Object>> responseDataEntity = restTemplate.exchange(urlTelecomList,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            Map<String, Object> bodyData = responseDataEntity.getBody();

            return bodyData;

        } catch (Exception e) {
            throw e;
        }

    }

    public Boolean importFiles(String provider, MultipartFile file)
            throws Exception {

        try {
            String urlImportFiles = billPropertiesConfig.getBrcUrl() + "/telecomservices/importfile";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            LinkedMultiValueMap<String, Object> requestBody = new LinkedMultiValueMap<>();
            requestBody.add("provider", provider);
            requestBody.add("file", file);

            ResponseEntity<List<Map<String, Object>>> responseDataEntity = restTemplate.exchange(urlImportFiles,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {
                    });

            return true;

        } catch (Exception e) {
            throw e;
        }

    }
}
