package com.bp.api.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bp.api.builders.QueryBuilder;
import com.bp.api.builders.QueryStringBuilder2;
import com.bp.api.configs.BrPropertiesConfig;
import com.bp.api.dto.CallProcedureDto;
import com.bp.api.helpers.ModelField;
import com.bp.api.helpers.OracleQueryBuilder;
import com.bp.api.helpers.StringHelper;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataQueryFilter;
import com.bp.api.helpers.query.DataTypeFilter;
import com.bp.api.models.QueryMode;
import com.bp.api.models.billRegister.CallProcedureResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class InternalService {

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private BillRegisterService billRegisterService;

        @Autowired
        private BrPropertiesConfig brPropertiesConfig;

        public List<Map<String, Object>> getProviders(List<DataFilter> dataFilters,
                        Optional<List<String>> includeFields,
                        Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
                List<Map<String, Object>> data = new ArrayList<>();

                QueryStringBuilder2 qb2 = new QueryStringBuilder2();

                String baseProviderColumns = OracleQueryBuilder.getColumns("p",
                                qb2.includeOrExcludeColumns(ModelField.providerFields, "provider",
                                                includeFields,
                                                excludeFields));

                String resultQuery = qb2.joinColumns(baseProviderColumns);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format("%s", resultQuery))
                                .from(String.format(
                                                "( SELECT p.*, row_number() over (partition by 1 order by 1) as rnum from BPDB.TB_PROVIDERS p ) p",
                                                resultQuery));

                DataQueryFilter dataQueryFilter = new DataQueryFilter();

                switch (queryMode) {

                        case SPECIFIC: {
                                /*
                                 * dataFilters.add(new DataFilter("check_is_not_deleted", "r.is_deleted",
                                 * DataTypeFilter.FILTER,
                                 * DataOperatorTypeFilter.EQUAL,
                                 * DataFormatTypeFilter.BOOLEAN, Optional.of(false)));
                                 */
                        }
                                break;
                        case ALL: {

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
                callProcedureDto.setProcedure("EXTERNAL_GET_DATA");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                List<?> rows = (List<?>) body.getData().get("result");

                for (Object row : rows) {
                        if (row instanceof Map<?, ?>) {
                                Map<?, ?> tempMap = (Map<?, ?>) row;

                                Map<String, Object> item = new HashMap<>();
                                for (Map.Entry<?, ?> entry : tempMap.entrySet()) {
                                        if (entry.getKey() instanceof String) {
                                                item.put(((String) entry.getKey()).toLowerCase(), entry.getValue());
                                        }
                                }

                                data.add(item);
                        }
                }

                return data;

        }

        public List<Map<String, Object>> getTbWsTxnLogs(List<DataFilter> dataFilters,
                        Optional<List<String>> includeFields,
                        Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
                List<Map<String, Object>> data = new ArrayList<>();

                QueryStringBuilder2 qb2 = new QueryStringBuilder2();

                String baseRoleColumns = OracleQueryBuilder.getColumns("twtl",
                                qb2.includeOrExcludeColumns(ModelField.tbWsTxnLogFields, "log",
                                                includeFields,
                                                excludeFields));

                String resultQuery = qb2.joinColumns(baseRoleColumns);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format("%s", resultQuery))
                                .from(String.format(
                                                "( SELECT twtl.*, row_number() over (partition by 1 order by 1) as rnum from BILLAPP.TB_WS_TXN_LOG twtl ) twtl",
                                                resultQuery));

                DataQueryFilter dataQueryFilter = new DataQueryFilter();

                switch (queryMode) {

                        case SPECIFIC: {
                                /*
                                 * dataFilters.add(new DataFilter("check_is_not_deleted", "r.is_deleted",
                                 * DataTypeFilter.FILTER,
                                 * DataOperatorTypeFilter.EQUAL,
                                 * DataFormatTypeFilter.BOOLEAN, Optional.of(false)));
                                 */
                        }
                                break;
                        case ALL: {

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
                callProcedureDto.setProcedure("EXTERNAL_GET_DATA");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                List<?> rows = (List<?>) body.getData().get("result");

                for (Object row : rows) {
                        if (row instanceof Map<?, ?>) {
                                Map<?, ?> tempMap = (Map<?, ?>) row;

                                Map<String, Object> item = new HashMap<>();
                                for (Map.Entry<?, ?> entry : tempMap.entrySet()) {
                                        if (entry.getKey() instanceof String) {
                                                item.put(((String) entry.getKey()).toLowerCase(), entry.getValue());
                                        }
                                }

                                data.add(item);
                        }
                }

                return data;

        }

        public Long getTbWsTxnLogCount(List<DataFilter> dataFilters) throws Exception {

                dataFilters.removeIf(
                                v -> v.getDataTypeFilter() == DataTypeFilter.LIMIT
                                                || v.getDataTypeFilter() == DataTypeFilter.OFFSET);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "COUNT(DISTINCT twtl.xref) as row"))
                                .from("BILLAPP.TB_WS_TXN_LOG twtl");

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
                callProcedureDto.setProcedure("EXTERNAL_GET_DATA");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                List<?> result = (List<?>) body.getData().get("result");

                Map<?, ?> row = (Map<?, ?>) result.get(0);

                data = Long.parseLong((String) row.get("row"));
                return data;
        }

}
