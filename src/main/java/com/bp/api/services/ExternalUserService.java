package com.bp.api.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bp.api.builders.QueryBuilder;
import com.bp.api.builders.QueryStringBuilder2;
import com.bp.api.configs.BrPropertiesConfig;
import com.bp.api.dto.CallProcedureDto;
import com.bp.api.dto.CallProcedureMultiDto;
import com.bp.api.dto.externalUser.CreateExternalUserAllowIp;
import com.bp.api.dto.externalUser.CreateExternalUserAllowPay;
import com.bp.api.dto.externalUser.CreateExternalUserConfigDto;
import com.bp.api.dto.externalUser.CreateExternalUserDto;
import com.bp.api.dto.externalUser.CreateExternalUserProvider;
import com.bp.api.exceptions.HttpException;
import com.bp.api.helpers.BillRegisterHelper;
import com.bp.api.helpers.ModelField;
import com.bp.api.helpers.OracleQueryBuilder;
import com.bp.api.helpers.ReflectionHelper;
import com.bp.api.helpers.StringHelper;
import com.bp.api.helpers.query.DataFilter;
import com.bp.api.helpers.query.DataQueryFilter;
import com.bp.api.models.QueryMode;
import com.bp.api.models.billRegister.CallProcedureResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ExternalUserService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BillRegisterService billRegisterService;

    @Autowired
    private BrPropertiesConfig brPropertiesConfig;

    @Autowired
    private ReflectionHelper reflectionHelper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Map<String, Object>> getAll(List<DataFilter> dataFilters,
            Optional<List<String>> includeFields,
            Optional<List<String>> excludeFields, QueryMode queryMode) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();

        QueryStringBuilder2 qb2 = new QueryStringBuilder2();

        String baseMainColumns = OracleQueryBuilder.getColumns("eu",
                qb2.includeOrExcludeColumns(ModelField.externalUserFields, "external_user",
                        includeFields,
                        excludeFields));

        String resultQuery = qb2.joinColumns(baseMainColumns);

        QueryBuilder queryBuilder = new QueryBuilder();

        queryBuilder
                .select(String.format("%s", resultQuery))
                .from(String.format(
                        "( SELECT eu.*, row_number() over (partition by 1 order by 1) as rnum from BILLAPP.TB_EDL_EXTERNAL_USER eu ) eu",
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

    public CreateExternalUserDto createOne(CreateExternalUserDto inputDto) throws Exception {

        Map<String, Object> parameters = new HashMap<>();

        parameters.put("p_username", BillRegisterHelper.getParameterValue(inputDto.getUsername(), ""));
        parameters.put("p_pwd", BillRegisterHelper.getParameterValue(passwordEncoder.encode(inputDto.getPwd()), ""));
        parameters.put("p_role_id", BillRegisterHelper.getParameterValue(inputDto.getRoleId(), ""));
        parameters.put("p_api_key", BillRegisterHelper.getParameterValue(inputDto.getApiKey(), ""));

        CallProcedureDto callProcedureDto = new CallProcedureDto();
        callProcedureDto.setXRef(System.currentTimeMillis());
        callProcedureDto.setParameters(parameters);
        callProcedureDto.setProcedure("EXTERNAL_CREATE_USER");

        CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                new TypeReference<CallProcedureResponse>() {

                });

        String errorMessage = (String) body.getData().get("new_error_message");
        if (errorMessage != null) {
            throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
        }

        String newUsername = (String) body.getData().get("new_username");

        return inputDto;
    }

    public CreateExternalUserConfigDto createConfigOne(CreateExternalUserConfigDto inputDto) throws Exception {

        Map<String, Object> parameters = new HashMap<>();

        parameters.put("p_username", BillRegisterHelper.getParameterValue(inputDto.getUsername(), ""));
        parameters.put("p_deduct_money", BillRegisterHelper.getParameterValue(inputDto.getDeductMoney(), ""));

        CallProcedureDto callProcedureDto = new CallProcedureDto();
        callProcedureDto.setXRef(System.currentTimeMillis());
        callProcedureDto.setParameters(parameters);
        callProcedureDto.setProcedure("EXTERNAL_CREATE_USER_CONFIG");

        CallProcedureResponse body = objectMapper.convertValue(billRegisterService
                .executeCallProcedure(brPropertiesConfig.getBrToken(), callProcedureDto),
                new TypeReference<CallProcedureResponse>() {

                });

        String errorMessage = (String) body.getData().get("new_error_message");
        if (errorMessage != null) {
            throw new HttpException(errorMessage, HttpStatus.BAD_REQUEST);
        }

        String newUsername = (String) body.getData().get("new_username");

        return inputDto;
    }

    public List<CreateExternalUserProvider> createProviders(List<CreateExternalUserProvider> inputDto)
            throws Exception {

        CallProcedureMultiDto callProcedureDto = new CallProcedureMultiDto();
        callProcedureDto.setParameters(reflectionHelper.convertWithPrefix(inputDto, "p_", ""));
        callProcedureDto.setProcedure("EXTERNAL_CREATE_PROVIDER");
        this.billRegisterService.executeMultiInsert(
                brPropertiesConfig.getBrToken(),
                callProcedureDto);

        return inputDto;
    }

    public List<CreateExternalUserAllowIp> createAllowIps(List<CreateExternalUserAllowIp> inputDto)
            throws Exception {

        CallProcedureMultiDto callProcedureDto = new CallProcedureMultiDto();
        callProcedureDto.setParameters(reflectionHelper.convertWithPrefix(inputDto, "p_", ""));
        callProcedureDto.setProcedure("EXTERNAL_CREATE_ALLOW_IP");
        this.billRegisterService.executeMultiInsert(
                brPropertiesConfig.getBrToken(),
                callProcedureDto);

        return inputDto;
    }

    public List<CreateExternalUserAllowPay> createAllowPays(List<CreateExternalUserAllowPay> inputDto)
            throws Exception {

        CallProcedureMultiDto callProcedureDto = new CallProcedureMultiDto();
        callProcedureDto.setParameters(reflectionHelper.convertWithPrefix(inputDto, "p_", ""));
        callProcedureDto.setProcedure("EXTERNAL_CREATE_ALLOW_PAY");
        this.billRegisterService.executeMultiInsert(
                brPropertiesConfig.getBrToken(),
                callProcedureDto);

        return inputDto;
    }

}
