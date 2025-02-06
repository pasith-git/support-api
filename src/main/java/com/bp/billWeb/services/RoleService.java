package com.bp.billWeb.services;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.bp.billWeb.builders.QueryBuilder;
import com.bp.billWeb.builders.QueryStringBuilder2;
import com.bp.billWeb.configs.BrPropertiesConfig;
import com.bp.billWeb.dto.CallProcedureDto;
import com.bp.billWeb.dto.CreateRoleDto;
import com.bp.billWeb.dto.UpdateRoleDto;
import com.bp.billWeb.exceptions.HttpException;
import com.bp.billWeb.helpers.BillRegisterHelper;
import com.bp.billWeb.helpers.ModelField;
import com.bp.billWeb.helpers.StringHelper;
import com.bp.billWeb.helpers.query.DataFilter;
import com.bp.billWeb.helpers.query.DataFormatTypeFilter;
import com.bp.billWeb.helpers.query.DataOperatorTypeFilter;
import com.bp.billWeb.helpers.query.DataQueryFilter;
import com.bp.billWeb.helpers.query.DataTypeFilter;
import com.bp.billWeb.helpers.query.JsonHelper;
import com.bp.billWeb.models.QueryMode;
import com.bp.billWeb.models.billRegister.CallProcedureResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class RoleService {

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private BillRegisterService billRegisterService;

        @Autowired
        private BrPropertiesConfig brPropertiesConfig;

        public List<Map<String, Object>> getAll(List<DataFilter> dataFilters,
                        Optional<List<String>> includeFields,
                        Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
                List<Map<String, Object>> data = new ArrayList<>();

                QueryStringBuilder2 qb2 = new QueryStringBuilder2();

                String baseRoleColumns = qb2.getColumns("r",
                                qb2.includeOrExcludeColumns(ModelField.roleFields, "role", includeFields,
                                                excludeFields));

                String resultQuery = qb2.joinColumns(baseRoleColumns);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "JSON_OBJECT(%s) as row",
                                                resultQuery))
                                .groupBy("r.id")
                                .from("tb_role r");

                DataQueryFilter dataQueryFilter = new DataQueryFilter();

                switch (queryMode) {
                        case SPECIFIC: {
                                dataFilters.add(new DataFilter("check_is_not_deleted", "r.is_deleted",
                                                DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.BOOLEAN, Optional.of(false)));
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
                callProcedureDto.setProcedure("BILLWEB_GET_DATA");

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
                                                "COUNT(DISTINCT r.id) as row"))
                                .from("tb_role r");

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
                callProcedureDto.setProcedure("BILLWEB_GET_DATA");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                List<?> result = (List<?>) body.getData().get("result");

                Map<?, ?> row = (Map<?, ?>) result.get(0);

                data = Long.parseLong((String) row.get("row"));
                return data;
        }

        public Map<String, Object> createOne(CreateRoleDto inputDto) throws Exception {

                Map<String, Object> parameters = new HashMap<>();

                parameters.put("p_name", BillRegisterHelper.getParameterValue(inputDto.getName(), ""));
                parameters.put("p_description", BillRegisterHelper.getParameterValue(inputDto.getDescription(), ""));
                parameters.put("p_is_deleted", BillRegisterHelper.getParameterValue(inputDto.getIsDeleted(), ""));

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILLWEB_CREATE_ROLE");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                String errorMessage = (String) body.getData().get("new_error_message");
                if (errorMessage != null) {
                        throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                }

                Long newRoleId = Long.parseLong((String) body.getData().get("new_role_id"));

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("feid", "r.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(newRoleId)));

                List<Map<String, Object>> data = this.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()), QueryMode.ALL);

                return data.size() > 0 ? data.get(0) : null;
        }

        public Map<String, Object> updateOne(Long inputId, UpdateRoleDto inputDto)
                        throws Exception {

                Map<String, Object> parameters = new HashMap<>();

                parameters.put("p_role_id", inputId);
                parameters.put("p_name", BillRegisterHelper.getParameterValue(inputDto.getName(), ""));
                parameters.put("p_description", BillRegisterHelper.getParameterValue(inputDto.getDescription(), ""));
                parameters.put("p_is_deleted", BillRegisterHelper.getParameterValue(inputDto.getIsDeleted(), ""));
                parameters.put("p_clear_description",
                                BillRegisterHelper.getParameterValue(inputDto.getClearDescription(), ""));

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILLWEB_UPDATE_ROLE");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                String errorMessage = (String) body.getData().get("new_error_message");
                if (errorMessage != null) {
                        throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                }

                Long newRoleId = Long.parseLong((String) body.getData().get("new_role_id"));

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("feid", "r.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(newRoleId)));

                List<Map<String, Object>> data = this.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()), QueryMode.ALL);

                return data.size() > 0 ? data.get(0) : null;

        }

        public void deleteMany(Set<Long> inputIds) throws Exception {

                String queryBuilderStr = String.format(
                                "UPDATE tb_role SET is_deleted = TRUE WHERE id IN (%s) AND is_deleted = FALSE",
                                inputIds.stream().map(String::valueOf).collect(Collectors.joining(", ")));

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
                callProcedureDto.setProcedure("BILLWEB_GET_DATA");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {
                                });
        }

        public void deleteManyForever(Set<Long> inputIds) throws Exception {

                String queryBuilderStr = String.format("DELETE FROM tb_role WHERE id IN (%s) AND is_deleted = FALSE",
                                inputIds.stream().map(String::valueOf).collect(Collectors.joining(", ")));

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
                callProcedureDto.setProcedure("BILLWEB_GET_DATA");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {
                                });
        }

}
