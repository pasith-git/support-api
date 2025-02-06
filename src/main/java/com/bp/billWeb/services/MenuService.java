package com.bp.billWeb.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.bp.billWeb.builders.QueryBuilder;
import com.bp.billWeb.builders.QueryStringBuilder2;
import com.bp.billWeb.configs.BrPropertiesConfig;
import com.bp.billWeb.dto.CallProcedureDto;
import com.bp.billWeb.dto.CreateMenuDto;
import com.bp.billWeb.dto.UpdateMenuDto;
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
public class MenuService {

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

                String baseMenuColumns = qb2.getColumns("m",
                                qb2.includeOrExcludeColumns(ModelField.menuFields, "menu", includeFields,
                                                excludeFields));
                String baseParentMenuColumns = qb2.getColumns("pm",
                                qb2.includeOrExcludeColumns(ModelField.menuFields, "menu.parent_menu", includeFields,
                                                excludeFields));

                QueryBuilder queryParentMenuBuilder = new QueryBuilder();

                queryParentMenuBuilder
                                .select(String.format(
                                                "JSON_OBJECT(%s)",
                                                baseParentMenuColumns))
                                .where("pm.id = m.parent_id AND pm.is_deleted = FALSE")
                                .from("tb_menu pm");

                String parentMenuColumns = qb2.getBlankOrColumns(
                                qb2.existColumn("menu.parent_menu", includeFields, excludeFields),
                                "'parent_menu', " + qb2.getSafetyJsonObject(queryParentMenuBuilder.build()));

                String resultQuery = qb2.joinColumns(baseMenuColumns, parentMenuColumns);

                QueryBuilder queryBuilder = new QueryBuilder();

                queryBuilder
                                .select(String.format(
                                                "JSON_OBJECT(%s) as row",
                                                resultQuery))
                                .join("LEFT JOIN tb_role r ON r.id = m.role_id")
                                .join("LEFT JOIN tb_menu pm ON pm.id = m.parent_id")
                                .join("LEFT JOIN tb_role pr ON pr.id = pm.role_id")
                                .from("tb_menu m");
                DataQueryFilter dataQueryFilter = new DataQueryFilter();

                switch (queryMode) {
                        case ALL: {
                                ;
                        }
                                break;
                        case SPECIFIC: {
                                dataFilters.add(new DataFilter("check_is_not_deleted", "m.is_deleted",
                                                DataTypeFilter.FILTER,
                                                DataOperatorTypeFilter.EQUAL,
                                                DataFormatTypeFilter.BOOLEAN, Optional.of(false)));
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
                                                "COUNT(DISTINCT m.id) as row"))
                                .join("LEFT JOIN tb_role r ON r.id = m.role_id")
                                .join("LEFT JOIN tb_menu pm ON pm.id = m.parent_id")
                                .join("LEFT JOIN tb_role pr ON pr.id = pm.role_id")
                                .from("tb_menu m");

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

        public Map<String, Object> createOne(CreateMenuDto inputDto) throws Exception {
                Map<String, Object> parameters = new HashMap<>();
                parameters.put("p_title", BillRegisterHelper.getParameterValue(inputDto.getTitle(), ""));
                parameters.put("p_icon", BillRegisterHelper.getParameterValue(inputDto.getIcon(), ""));
                parameters.put("p_url", BillRegisterHelper.getParameterValue(inputDto.getUrl(), ""));
                parameters.put("p_order_number", BillRegisterHelper.getParameterValue(inputDto.getOrderNumber(), 0));
                parameters.put("p_parent_id", BillRegisterHelper.getParameterValue(inputDto.getParentId(), ""));
                parameters.put("p_role_id", BillRegisterHelper.getParameterValue(inputDto.getRoleId(), ""));
                parameters.put("p_is_deleted", BillRegisterHelper.getParameterValue(inputDto.getIsDeleted(), ""));
                parameters.put("p_is_active", BillRegisterHelper.getParameterValue(inputDto.getIsActive(), ""));

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILLWEB_CREATE_MENU");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                String errorMessage = (String) body.getData().get("new_error_message");
                if (errorMessage != null) {
                        throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                }

                Long newMenuId = Long.parseLong((String) body.getData().get("new_menu_id"));

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("femid", "m.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(newMenuId)));

                List<Map<String, Object>> data = this.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()), QueryMode.ALL);

                return data.size() > 0 ? data.get(0) : null;
        }

        public Map<String, Object> updateOne(Long inputId, UpdateMenuDto inputDto)
                        throws Exception {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("p_menu_id", BillRegisterHelper.getParameterValue(inputId, ""));
                parameters.put("p_title", BillRegisterHelper.getParameterValue(inputDto.getTitle(), ""));
                parameters.put("p_icon", BillRegisterHelper.getParameterValue(inputDto.getIcon(), ""));
                parameters.put("p_url", BillRegisterHelper.getParameterValue(inputDto.getUrl(), ""));
                parameters.put("p_order_number", BillRegisterHelper.getParameterValue(inputDto.getOrderNumber(), ""));
                parameters.put("p_parent_id", BillRegisterHelper.getParameterValue(inputDto.getParentId(), ""));
                parameters.put("p_role_id", BillRegisterHelper.getParameterValue(inputDto.getRoleId(), ""));
                parameters.put("p_is_deleted", BillRegisterHelper.getParameterValue(inputDto.getIsDeleted(), ""));
                parameters.put("p_clear_icon", BillRegisterHelper.getParameterValue(inputDto.getClearIcon(), ""));
                parameters.put("p_clear_url", BillRegisterHelper.getParameterValue(inputDto.getClearUrl(), ""));
                parameters.put("p_clear_parent", BillRegisterHelper.getParameterValue(inputDto.getClearParent(), ""));
                parameters.put("p_clear_role", BillRegisterHelper.getParameterValue(inputDto.getClearRole(), ""));
                parameters.put("p_is_active", BillRegisterHelper.getParameterValue(inputDto.getIsActive(), ""));

                CallProcedureDto callProcedureDto = new CallProcedureDto();
                callProcedureDto.setXRef(System.currentTimeMillis());
                callProcedureDto.setParameters(parameters);
                callProcedureDto.setProcedure("BILLWEB_UPDATE_MENU");

                CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                                new TypeReference<CallProcedureResponse>() {

                                });

                String errorMessage = (String) body.getData().get("new_error_message");
                if (errorMessage != null) {
                        throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
                }

                Long newMenuId = Long.parseLong((String) body.getData().get("new_menu_id"));

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                dataFilters.add(new DataFilter("femid", "m.id",
                                DataTypeFilter.FILTER,
                                DataOperatorTypeFilter.EQUAL,
                                DataFormatTypeFilter.STRING, Optional.of(newMenuId)));

                List<Map<String, Object>> data = this.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()), QueryMode.ALL);

                return data.size() > 0 ? data.get(0) : null;
        }

        public void deleteMany(List<Long> inputIds) throws Exception {

                String queryBuilderStr = String.format(
                                "UPDATE tb_menu SET is_deleted = TRUE WHERE id IN (%s) AND is_deleted = FALSE",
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

                String queryBuilderStr = String.format("DELETE FROM tb_menu WHERE id IN (%s) AND is_deleted = FALSE",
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
