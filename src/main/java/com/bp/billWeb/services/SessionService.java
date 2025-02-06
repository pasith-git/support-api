package com.bp.billWeb.services;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bp.billWeb.builders.QueryBuilder;
import com.bp.billWeb.builders.QueryStringBuilder2;
import com.bp.billWeb.configs.BrPropertiesConfig;
import com.bp.billWeb.dto.CallProcedureDto;
import com.bp.billWeb.dto.CreateSessionDto;
import com.bp.billWeb.dto.UpdateSessionDto;
import com.bp.billWeb.exceptions.HttpException;
import com.bp.billWeb.helpers.BillRegisterHelper;
import com.bp.billWeb.helpers.DateHelper;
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
public class SessionService {

        @Autowired
        private UserService userService;

        @Autowired
        private RoleService roleService;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private RestTemplate restTemplate;

        @Autowired
        private BrPropertiesConfig brPropertiesConfig;

        @Autowired
        private BillRegisterService billRegisterService;

        public List<Map<String, Object>> getAll(List<DataFilter> dataFilters,
                        Optional<List<String>> includeFields,
                        Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
                List<Map<String, Object>> data = new ArrayList<>();

                QueryStringBuilder2 qb2 = new QueryStringBuilder2();

                String baseSessionColumns = qb2.getColumns("s",
                                qb2.includeOrExcludeColumns(ModelField.sessionFields, "session", includeFields,
                                                excludeFields));
                String baseUserColumns = qb2.getColumns("u",
                                qb2.includeOrExcludeColumns(ModelField.userFields, "session.user", includeFields,
                                                excludeFields));
                String baseRoleColumns = qb2.getColumns("r",
                                qb2.includeOrExcludeColumns(ModelField.roleFields, "session.user.role", includeFields,
                                                excludeFields));

                QueryBuilder queryRoleBuilder = new QueryBuilder();

                queryRoleBuilder
                                .select(String.format(
                                                "JSON_ARRAYAGG(JSON_OBJECT(%s))",
                                                qb2.joinColumns(baseRoleColumns)))
                                .join("LEFT JOIN tb_user_role ur ON ur.user_id = u.id")
                                .where("ur.role_id = r.id AND r.is_deleted = FALSE")
                                .from("tb_role r");

                String roleColumns = qb2.getBlankOrColumns(
                                qb2.existColumn("session.user.roles", includeFields, excludeFields),
                                "'roles', " + qb2.getSafetyJsonArrayObject(queryRoleBuilder.build()));

                QueryBuilder queryUserBuilder = new QueryBuilder();

                queryUserBuilder
                                .select(String.format(
                                                "JSON_OBJECT(%s)",
                                                qb2.joinColumns(baseUserColumns, roleColumns)))
                                .where("u.id = s.user_id AND u.is_active = TRUE AND u.is_deleted = FALSE")
                                .from("tb_user u");

                String userColumns = qb2.getBlankOrColumns(
                                qb2.existColumn("session.user", includeFields, excludeFields),
                                "'user', " + qb2.getSafetyJsonObject(queryUserBuilder.build()));

                String resultQuery = qb2.joinColumns(baseSessionColumns, userColumns);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "JSON_OBJECT(%s) as row",
                                                resultQuery))
                                .join("LEFT JOIN tb_user u ON u.id = s.user_id")
                                .join("LEFT JOIN tb_user_role ur ON ur.user_id = u.id")
                                .join("LEFT JOIN tb_role r ON ur.role_id = r.id")
                                .groupBy("s.id")
                                .from("tb_session s");

                DataQueryFilter dataQueryFilter = new DataQueryFilter();

                switch (queryMode) {
                        case SPECIFIC: {

                                dataFilters.add(new DataFilter("check_is_not_deleted", "s.is_deleted",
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
                                .executeCallProcedure(brPropertiesConfig.getBrToken(),
                                                callProcedureDto),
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
                                                "COUNT(DISTINCT s.id) as row"))
                                .join("LEFT JOIN tb_user u ON u.id = s.user_id")
                                .join("LEFT JOIN tb_user_role ur ON ur.user_id = u.id")
                                .join("LEFT JOIN tb_role r ON ur.role_id = r.id")
                                .from("tb_session s");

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
                                .executeCallProcedure(brPropertiesConfig.getBrToken(),
                                                callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                List<?> result = (List<?>) body.getData().get("result");

                Map<?, ?> row = (Map<?, ?>) result.get(0);

                data = Long.parseLong((String) row.get("row"));
                return data;
        }

        public Map<String, Object> createOne(CreateSessionDto inputDto) throws Exception {

                Map<String, Object> parameters = new HashMap<>();

                parameters.put("p_auth_token", BillRegisterHelper.getParameterValue(inputDto.getAuthToken(), ""));
                parameters.put("p_auth_token_expiry", BillRegisterHelper.getParameterValue(
                                inputDto.getAuthTokenExpiry() != null
                                                ? Timestamp.valueOf(DateHelper
                                                                .convertStringToLocalDateTime(
                                                                                inputDto.getAuthTokenExpiry(),
                                                                                DateHelper.DATE_TIME))
                                                : null,
                                ""));
                parameters.put("p_refresh_token", BillRegisterHelper.getParameterValue(inputDto.getRefreshToken(), ""));
                parameters.put("p_refresh_token_expiry",
                                BillRegisterHelper.getParameterValue(inputDto.getRefreshTokenExpiry() != null
                                                ? Timestamp.valueOf(DateHelper
                                                                .convertStringToLocalDateTime(inputDto
                                                                                .getRefreshTokenExpiry(),
                                                                                DateHelper.DATE_TIME))
                                                : null, ""));
                parameters.put("p_user_agent", BillRegisterHelper.getParameterValue(inputDto.getUserAgent(), ""));
                parameters.put("p_ip_address", BillRegisterHelper.getParameterValue(inputDto.getIpAddress(), ""));
                parameters.put("p_user_id", BillRegisterHelper.getParameterValue(inputDto.getUserId(), ""));
                parameters.put("p_role_id", BillRegisterHelper.getParameterValue(inputDto.getRoleId(), ""));
                parameters.put("p_is_deleted", BillRegisterHelper.getParameterValue(inputDto.getIsDeleted(), ""));

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILLWEB_CREATE_SESSION");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(),
                                                callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                String errorMessage = (String) body.getData().get("new_error_message");
                if (errorMessage != null) {
                        throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                }

                Long newSessionId = Long.parseLong((String) body.getData().get("new_session_id"));

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("fesid", "s.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(newSessionId)));

                List<Map<String, Object>> data = this.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()), QueryMode.ALL);

                return data.size() > 0 ? data.get(0) : null;
        }

        public Map<String, Object> updateOne(Long inputId, UpdateSessionDto inputDto)
                        throws Exception {

                Map<String, Object> parameters = new HashMap<>();

                parameters.put("p_session_id", inputId);
                parameters.put("p_auth_token", BillRegisterHelper.getParameterValue(inputDto.getAuthToken(), ""));
                parameters.put("p_auth_token_expiry", BillRegisterHelper.getParameterValue(
                                inputDto.getAuthTokenExpiry() != null
                                                ? Timestamp.valueOf(DateHelper
                                                                .convertStringToLocalDateTime(
                                                                                inputDto.getAuthTokenExpiry(),
                                                                                DateHelper.DATE_TIME))
                                                : null,
                                ""));
                parameters.put("p_refresh_token", BillRegisterHelper.getParameterValue(inputDto.getRefreshToken(), ""));
                parameters.put("p_refresh_token_expiry",
                                BillRegisterHelper.getParameterValue(inputDto.getRefreshTokenExpiry() != null
                                                ? Timestamp.valueOf(DateHelper
                                                                .convertStringToLocalDateTime(inputDto
                                                                                .getRefreshTokenExpiry(),
                                                                                DateHelper.DATE_TIME))
                                                : null, ""));
                parameters.put("p_user_agent", BillRegisterHelper.getParameterValue(inputDto.getUserAgent(), ""));
                parameters.put("p_ip_address", BillRegisterHelper.getParameterValue(inputDto.getIpAddress(), ""));
                parameters.put("p_user_id", BillRegisterHelper.getParameterValue(inputDto.getUserId(), ""));
                parameters.put("p_role_id", BillRegisterHelper.getParameterValue(inputDto.getRoleId(), ""));
                parameters.put("p_is_deleted", BillRegisterHelper.getParameterValue(inputDto.getIsDeleted(), ""));

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILLWEB_UPDATE_SESSION");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(),
                                                callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                String errorMessage = (String) body.getData().get("new_error_message");
                if (errorMessage != null) {
                        throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                }

                Long newSessionId = Long.parseLong((String) body.getData().get("new_session_id"));

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("fessid", "s.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(newSessionId)));

                List<Map<String, Object>> data = this.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()), QueryMode.ALL);

                return data.size() > 0 ? data.get(0) : null;
        }

        public void deleteMany(List<Long> inputIds) throws Exception {

                String queryBuilderStr = String.format(
                                "UPDATE tb_session SET is_deleted = TRUE WHERE id IN (%s) AND is_deleted = FALSE",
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
                                .executeCallProcedure(brPropertiesConfig.getBrToken(),
                                                callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {
                                });
        }

        public void deleteManyForever(List<Long> inputIds) throws Exception {

                String queryBuilderStr = String.format("DELETE FROM sessions WHERE id IN (%s) AND is_deleted = FALSE",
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
                                .executeCallProcedure(brPropertiesConfig.getBrToken(),
                                                callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {
                                });
        }
}
