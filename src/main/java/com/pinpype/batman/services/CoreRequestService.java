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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.helpers.DateHelper;
import com.pinpype.batman.helpers.MessageHelper;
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

    public List<Map<String, Object>> getAll() throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();
        HikariDataSource dataSource = hikariConnector.connectBillDb();
        String sql = "SELECT * FROM tb_core_request";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    CoreRequest item = new CoreRequest();
                    mapResultSetToCoreRequestModel(item, resultSet, "");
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
