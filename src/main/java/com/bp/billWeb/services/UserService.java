package com.bp.billWeb.services;

import java.sql.Connection;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bp.billWeb.builders.QueryBuilder;
import com.bp.billWeb.builders.QueryStringBuilder2;
import com.bp.billWeb.configs.BrPropertiesConfig;
import com.bp.billWeb.dto.CallProcedureDto;
import com.bp.billWeb.dto.CreateUserDto;
import com.bp.billWeb.dto.UpdateUserDto;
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
public class UserService {

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private BillRegisterService billRegisterService;

        @Autowired
        private BrPropertiesConfig brPropertiesConfig;

        public PasswordEncoder passwordEncoder() {
                return new Argon2PasswordEncoder(
                                16,
                                32,
                                4,
                                8,
                                2);
        }

        public List<Map<String, Object>> getAll(List<DataFilter> dataFilters,
                        Optional<List<String>> includeFields,
                        Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
                List<Map<String, Object>> data = new ArrayList<>();

                QueryStringBuilder2 qb2 = new QueryStringBuilder2();

                String baseUserColumns = qb2.getColumns("u",
                                qb2.includeOrExcludeColumns(ModelField.userFields, "user", includeFields,
                                                excludeFields));
                String baseRoleColumns = qb2.getColumns("r",
                                qb2.includeOrExcludeColumns(ModelField.roleFields, "user.roles", includeFields,
                                                excludeFields));

                QueryBuilder queryRoleBuilder = new QueryBuilder();

                queryRoleBuilder
                                .select(String.format(
                                                "JSON_ARRAYAGG(JSON_OBJECT(%s))",
                                                qb2.joinColumns(baseRoleColumns)))
                                .join("LEFT JOIN tb_user_role ur ON ur.user_id = u.id")
                                .where("ur.role_id = r.id AND r.is_deleted = FALSE")
                                .from("tb_role r");

                String roleColumns = qb2.getBlankOrColumns(qb2.existColumn("user.roles", includeFields, excludeFields),
                                "'roles', " + qb2.getSafetyJsonArrayObject(queryRoleBuilder.build()));

                String resultQuery = qb2.joinColumns(baseUserColumns, roleColumns);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "JSON_OBJECT(%s) as row",
                                                resultQuery))
                                .join("LEFT JOIN tb_user_role ur ON ur.user_id = u.id")
                                .join("LEFT JOIN tb_role r ON ur.role_id = r.id")
                                .groupBy("u.id")
                                .from("tb_user u");

                DataQueryFilter dataQueryFilter = new DataQueryFilter();

                switch (queryMode) {
                        case ALL: {
                                ;
                        }
                                break;
                        case SPECIFIC: {
                                dataFilters.add(new DataFilter("check_is_not_deleted", "u.is_deleted",
                                                DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.BOOLEAN, Optional.of(false)));

                                /*
                                 * dataFilters.add(new DataFilter("check_is_active", "u.is_active",
                                 * DataTypeFilter.FILTER,
                                 * DataOperatorTypeFilter.EQUAL,
                                 * DataFormatTypeFilter.BOOLEAN, Optional.of(true)));
                                 */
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
                                                "COUNT(DISTINCT u.id) as row"))
                                .join("LEFT JOIN tb_user_role ur ON ur.user_id = u.id")
                                .join("LEFT JOIN tb_role r ON ur.role_id = r.id")
                                .from("tb_user u");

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

        public Map<String, Object> createOne(CreateUserDto inputDto) throws Exception {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("p_fullname", BillRegisterHelper.getParameterValue(inputDto.getFullname(), ""));
                parameters.put("p_username", BillRegisterHelper.getParameterValue(inputDto.getUsername(), ""));
                parameters.put("p_email", BillRegisterHelper.getParameterValue(inputDto.getEmail(), ""));
                parameters.put("p_password", BillRegisterHelper
                                .getParameterValue(this.passwordEncoder().encode(inputDto.getPassword()), ""));
                parameters.put("p_is_active", BillRegisterHelper.getParameterValue(inputDto.getIsActive(), ""));
                parameters.put("p_is_deleted", BillRegisterHelper.getParameterValue(inputDto.getIsDeleted(), ""));
                parameters.put("p_role_ids",
                                BillRegisterHelper.getParameterValue(inputDto.getRoleIds().size() > 0
                                                ? String.join(", ", inputDto.getRoleIds().stream()
                                                                .map(v -> v.toString()).toList())
                                                : null, ""));
                parameters.put("p_profile_image_path",
                                BillRegisterHelper.getParameterValue(inputDto.getProfileImagePath(), ""));
                parameters.put("p_last_login", BillRegisterHelper.getParameterValue(inputDto.getLastLogin() != null
                                ? Timestamp.valueOf(DateHelper
                                                .convertStringToLocalDateTime(inputDto.getLastLogin(),
                                                                DateHelper.DATE_TIME))
                                : null, ""));
                parameters.put("p_user_id", BillRegisterHelper.getParameterValue(inputDto.getUserId(), ""));
                parameters.put("p_user_level", BillRegisterHelper.getParameterValue(inputDto.getUserLevel(), ""));
                parameters.put("p_user_status", BillRegisterHelper.getParameterValue(inputDto.getUserStatus(), ""));
                parameters.put("p_department_no", BillRegisterHelper.getParameterValue(inputDto.getDepartmentNo(), ""));
                parameters.put("p_original_profile_image_name",
                                BillRegisterHelper.getParameterValue(inputDto.getOriginalProfileImageName(), ""));
                parameters.put("p_is_reset_password",
                                BillRegisterHelper.getParameterValue(inputDto.getIsResetPassword(), ""));
                parameters.put("p_is_from_bp_team",
                                BillRegisterHelper.getParameterValue(inputDto.getIsFromBpTeam(), ""));
                parameters.put("p_phone_number",
                                BillRegisterHelper.getParameterValue(inputDto.getPhoneNumber(), ""));

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILLWEB_CREATE_USER");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                String errorMessage = (String) body.getData().get("new_error_message");
                if (errorMessage != null) {
                        throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                }

                Long newUserId = Long.parseLong((String) body.getData().get("new_user_id"));

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("feuid", "u.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(newUserId)));

                List<Map<String, Object>> data = this.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()), QueryMode.ALL);

                return data.size() > 0 ? data.get(0) : null;
        }

        public Map<String, Object> updateOne(Long inputId, UpdateUserDto inputDto)
                        throws Exception {

                Map<String, Object> parameters = new HashMap<>();

                String inputPassword = inputDto.getPassword() != null
                                ? this.passwordEncoder().encode(inputDto.getPassword())
                                : "";

                parameters.put("p_user_id", inputId);
                parameters.put("p_fullname", BillRegisterHelper.getParameterValue(inputDto.getFullname(), ""));
                parameters.put("p_username", BillRegisterHelper.getParameterValue(inputDto.getUsername(), ""));
                parameters.put("p_email", BillRegisterHelper.getParameterValue(inputDto.getEmail(), ""));
                parameters.put("p_password", BillRegisterHelper
                                .getParameterValue(inputPassword, ""));
                parameters.put("p_is_active", BillRegisterHelper.getParameterValue(inputDto.getIsActive(), ""));
                parameters.put("p_is_deleted", BillRegisterHelper.getParameterValue(inputDto.getIsDeleted(), ""));
                parameters.put("p_role_ids",
                                BillRegisterHelper.getParameterValue(inputDto.getRoleIds().size() > 0
                                                ? String.join(", ", inputDto.getRoleIds().stream()
                                                                .map(v -> v.toString()).toList())
                                                : null, ""));
                parameters.put("p_profile_image_path",
                                BillRegisterHelper.getParameterValue(inputDto.getProfileImagePath(), ""));
                parameters.put("p_last_login", BillRegisterHelper.getParameterValue(inputDto.getLastLogin() != null
                                ? Timestamp.valueOf(DateHelper
                                                .convertStringToLocalDateTime(inputDto.getLastLogin(),
                                                                DateHelper.DATE_TIME))
                                : null, ""));
                parameters.put("p_user_id_usage", BillRegisterHelper.getParameterValue(inputDto.getUserId(), ""));
                parameters.put("p_user_level", BillRegisterHelper.getParameterValue(inputDto.getUserLevel(), ""));
                parameters.put("p_user_status", BillRegisterHelper.getParameterValue(inputDto.getUserStatus(), ""));
                parameters.put("p_department_no", BillRegisterHelper.getParameterValue(inputDto.getDepartmentNo(), ""));
                parameters.put("p_original_profile_image_name",
                                BillRegisterHelper.getParameterValue(inputDto.getOriginalProfileImageName(), ""));
                parameters.put("p_clear_roles",
                                BillRegisterHelper.getParameterValue(inputDto.getClearRoles(), ""));
                parameters.put("p_clear_profile_image_path",
                                BillRegisterHelper.getParameterValue(inputDto.getClearProfileImagePath(), ""));
                parameters.put("p_clear_fullname",
                                BillRegisterHelper.getParameterValue(inputDto.getClearFullname(), ""));
                parameters.put("p_clear_email",
                                BillRegisterHelper.getParameterValue(inputDto.getClearEmail(), ""));
                parameters.put("p_clear_last_login",
                                BillRegisterHelper.getParameterValue(inputDto.getClearLastLogin(), ""));
                parameters.put("p_clear_user_id_usage",
                                BillRegisterHelper.getParameterValue(inputDto.getClearUserId(), ""));
                parameters.put("p_clear_user_level",
                                BillRegisterHelper.getParameterValue(inputDto.getClearRoles(), ""));
                parameters.put("p_clear_user_status",
                                BillRegisterHelper.getParameterValue(inputDto.getClearRoles(), ""));
                parameters.put("p_clear_department_no",
                                BillRegisterHelper.getParameterValue(inputDto.getClearRoles(), ""));
                parameters.put("p_clear_original_profile_image_name",
                                BillRegisterHelper.getParameterValue(inputDto.getClearRoles(), ""));
                parameters.put("p_is_reset_password",
                                BillRegisterHelper.getParameterValue(inputDto.getIsResetPassword(), ""));
                parameters.put("p_is_from_bp_team",
                                BillRegisterHelper.getParameterValue(inputDto.getIsFromBpTeam(), ""));
                parameters.put("p_phone_number",
                                BillRegisterHelper.getParameterValue(inputDto.getPhoneNumber(), ""));
                parameters.put("p_clear_phone_number",
                                BillRegisterHelper.getParameterValue(inputDto.getClearPhoneNumber(), ""));

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILLWEB_UPDATE_USER");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                String errorMessage = (String) body.getData().get("new_error_message");
                if (errorMessage != null) {
                        throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                }

                Long newUserId = Long.parseLong((String) body.getData().get("new_user_id"));

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("feuid", "u.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(newUserId)));

                List<Map<String, Object>> data = this.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()), QueryMode.ALL);

                return data.size() > 0 ? data.get(0) : null;
        }

        public void deleteMany(List<Long> inputIds) throws Exception {

                String queryBuilderStr = String.format(
                                "UPDATE tb_user SET is_deleted = TRUE WHERE id IN (%s) AND is_deleted = FALSE",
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

        public void deleteManyForever(List<Long> inputIds) throws Exception {

                String queryBuilderStr = String.format("DELETE FROM tb_user WHERE id IN (%s) AND is_deleted = FALSE",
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
