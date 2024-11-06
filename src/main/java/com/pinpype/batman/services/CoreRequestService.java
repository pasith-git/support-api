package com.pinpype.batman.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pinpype.batman.builders.QueryBuilder;
import com.pinpype.batman.builders.QueryStringBuilder;
import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.ModelField;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFilterQuery;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.models.CoreRequest;
import com.pinpype.batman.models.User;
import com.zaxxer.hikari.HikariDataSource;

@Service
public class CoreRequestService {

    @Autowired
    private HikariConnector hikariConnector;

    public void mapResultSetToCoreRequestModel(CoreRequest coreRequest, ResultSet resultSet, String inputPrefix)
            throws SQLException {
        String prefix = inputPrefix != "" ? inputPrefix : "";
        String serviceCode = resultSet.getString(String.format("%sservice_code", prefix));
        String xref = resultSet.getString(String.format("%sxref", prefix));
        String request = resultSet.getString(String.format("%srequest", prefix));
        String response = resultSet.getString(String.format("%sresponse", prefix));
        String httpCode = resultSet.getString(String.format("%shttp_code", prefix));
        String httpDesc = resultSet.getString(String.format("%shttp_desc", prefix));
        Long respTime = resultSet.getLong(String.format("%sresp_time", prefix));
        Timestamp dateLog = resultSet.getTimestamp(String.format("%sdate_log", prefix));
        String serverIp = resultSet.getString(String.format("%sserver_ip", prefix));
        coreRequest.setServiceCode(serviceCode);
        coreRequest.setXref(xref);
        coreRequest.setRequest(request);
        coreRequest.setResponse(response);
        coreRequest.setHttpCode(httpCode);
        coreRequest.setHttpDesc(httpDesc);
        coreRequest.setRespTime(respTime);
        coreRequest.setDateLog(DateHelper.convertToOffsetDateTime(dateLog));
        coreRequest.setServerIp(serverIp);
    }

    public List<Map<String, Object>> getAll(List<DataFilter> dataFilters) throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();
        HikariDataSource dataSource = hikariConnector.connectBillDb();

        String[] coreRequestColumns = List
                .of(ModelField.coreRequestFields)
                .toArray(String[]::new);

        String queryCoreRequestColumns = new QueryStringBuilder().setPrefix("tcr").setColumn(coreRequestColumns)
                .getQueryColumns();

        QueryBuilder queryBuilder = new QueryBuilder();

        String resultColumns = String.join(", ",
                List.of(queryCoreRequestColumns).stream()
                        .filter(value -> !value.isEmpty()).collect(Collectors.toList()));

        queryBuilder
                .select(String.format(
                        "%s",
                        resultColumns))
                .from("tb_core_request tcr");

        DataFilterQuery dataFilterQuery = new DataFilterQuery();

        dataFilterQuery.filter(dataFilters, queryBuilder);

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(queryBuilder.build())) {

            int i = 1;
            for (Map.Entry<String, Object> entry : dataFilterQuery.parameterList.entrySet()) {
                Object value = entry.getValue();
                preparedStatement.setObject(i, value);
                i++;
            }

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    CoreRequest item = new CoreRequest();
                    mapResultSetToCoreRequestModel(item, resultSet, "tcr.");
                    data.add(item.getDynamicProperties());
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
