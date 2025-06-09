package com.bp.api.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.bp.api.builders.QueryBuilder;
import com.bp.api.builders.QueryStringBuilder2;
import com.bp.api.configs.BrPropertiesConfig;
import com.bp.api.dto.CallProcedureDto;
import com.bp.api.exceptions.HttpException;
import com.bp.api.helpers.JsonHelper;
import com.bp.api.helpers.ModelField;
import com.bp.api.helpers.StringHelper;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataFormatTypeFilter;
import com.bp.api.helpers.query.DataOperatorTypeFilter;
import com.bp.api.helpers.query.DataQueryFilter;
import com.bp.api.helpers.query.DataTypeFilter;
import com.bp.api.models.QueryMode;
import com.bp.api.models.RestApi;
import com.bp.api.models.billRegister.CallProcedureResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class RestApiService {
        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private BrPropertiesConfig brPropertiesConfig;

        @Autowired
        private BillRegisterService billRegisterService;

        public List<Map<String, Object>> getAll(List<DataFilter> dataFilters,
                        Optional<List<String>> includeFields,
                        Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
                List<Map<String, Object>> data = new ArrayList<>();

                QueryStringBuilder2 qb2 = new QueryStringBuilder2();

                String baseErrorCodeColumns = qb2.getColumns("ra",
                                qb2.includeOrExcludeColumns(ModelField.restApiFields, "rest_api", includeFields,
                                                excludeFields));

                String resultQuery = qb2.joinColumns(baseErrorCodeColumns);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "JSON_OBJECT(%s) as row",
                                                resultQuery))
                                .from("TB_RESFULLAPI ra");
                DataQueryFilter dataQueryFilter = new DataQueryFilter();

                switch (queryMode) {
                        case ALL: {
                                ;
                        }
                                break;
                        case SPECIFIC: {
                                ;
                        }
                                break;
                }

                dataQueryFilter.filter(dataFilters, queryBuilder);

                String queryBuilderStr = StringHelper.replaceQuestionMarks(queryBuilder.build(),
                                dataQueryFilter.parameterList.entrySet().stream().map(Map.Entry::getValue)
                                                .collect(Collectors.toList()));

                Map<String, Object> parameters = new HashMap<>();
                String[] splittedQueryBuilderStr = StringHelper
                                .splitStringIntoFourPartitions(StringHelper.encodeBase64(queryBuilderStr));
                parameters.put("p_str_partition_1", splittedQueryBuilderStr[0]);
                parameters.put("p_str_partition_2", splittedQueryBuilderStr[1]);
                parameters.put("p_str_partition_3", splittedQueryBuilderStr[2]);
                parameters.put("p_str_partition_4", splittedQueryBuilderStr[3]);

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILL_REGISTER_GET_DATA");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                List<?> rows = (List<?>) body.getData().get("result");

                for (Object row : rows) {
                        Map<?, ?> safetyRow = (Map<?, ?>) row;
                        JsonNode jsonNode = objectMapper.readTree((String) safetyRow.get("row"));

                        JsonNode jsonResult = JsonHelper.parseNestedJsonStrings(jsonNode,
                                        objectMapper);

                        Map<String, Object> item = objectMapper.readValue(
                                        objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonResult),
                                        new TypeReference<Map<String, Object>>() {
                                        });

                        data.add(item);
                }

                return data;

        }

        public Long getCount(List<DataFilter> dataFilters) throws Exception {

                dataFilters.removeIf(
                                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT
                                                || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "COUNT(ra.provider_code) as row"))
                                .from("TB_RESFULLAPI ra");

                DataQueryFilter dataQueryFilter = new DataQueryFilter();

                dataQueryFilter.filter(dataFilters, queryBuilder);

                Long data = 0L;

                String queryBuilderStr = StringHelper.replaceQuestionMarks(queryBuilder.build(),
                                dataQueryFilter.parameterList.entrySet().stream().map(Map.Entry::getValue)
                                                .collect(Collectors.toList()));

                Map<String, Object> parameters = new HashMap<>();
                String[] splittedQueryBuilderStr = StringHelper
                                .splitStringIntoFourPartitions(StringHelper.encodeBase64(queryBuilderStr));
                parameters.put("p_str_partition_1", splittedQueryBuilderStr[0]);
                parameters.put("p_str_partition_2", splittedQueryBuilderStr[1]);
                parameters.put("p_str_partition_3", splittedQueryBuilderStr[2]);
                parameters.put("p_str_partition_4", splittedQueryBuilderStr[3]);

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILL_REGISTER_GET_DATA");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                List<?> result = (List<?>) body.getData().get("result");

                Map<?, ?> row = (Map<?, ?>) result.get(0);

                data = Long.parseLong((String) row.get("row"));
                return data;
        }

        public RestApi getByServices(String providerCode, String functionName, String source) throws Exception {
                List<DataFilter> dataFilters = new ArrayList<>();

                dataFilters.add(new DataFilter("fs", "ra.status", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of("A")));

                dataFilters.add(new DataFilter("frpc", "ra.provider_code", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(providerCode)));

                dataFilters.add(new DataFilter("frf", "ra.functions", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(functionName)));

                dataFilters.add(new DataFilter("fs2", "ra.source", DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(source)));

                List<Map<String, Object>> result = getAll(dataFilters, Optional.of(List.of()), Optional.of(List.of()),
                                QueryMode.ALL);

                if (result.isEmpty()) {
                        throw new HttpException("Rest api not found", HttpStatus.NOT_FOUND);
                }

                Map<String, Object> item = result.get(0);

                return objectMapper.convertValue(item, RestApi.class);
        }
}
