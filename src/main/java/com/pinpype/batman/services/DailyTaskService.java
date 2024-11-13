package com.pinpype.batman.services;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.pinpype.batman.connectors.HikariConnector;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataFormatTypeFilter;
import com.pinpype.batman.helpers.query.DataOperatorTypeFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.helpers.query.SeperatorFilter;
import com.zaxxer.hikari.HikariDataSource;

@Service
public class DailyTaskService {

    @Autowired
    private SubscriptionTrackingService subscriptionTrackingService;

    @Autowired
    private HikariConnector hikariConnector;

    // @Scheduled(cron = "0 0 0 * * ?")
    public void runAtMidnight() throws Exception {
        HikariDataSource dataSource = hikariConnector.connect();
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            List<DataFilter> dataFilters = new ArrayList<DataFilter>();

            dataFilters.add(new DataFilter("fd1", "fd1",
                    DataTypeFilter.FILTER,
                    DataOperatorTypeFilter.ANY,
                    DataFormatTypeFilter.DATE,
                    SeperatorFilter.AND,
                    Optional.of(String.format(" NOW() NOT BETWEEN start_date AND end_date AND auto_renew IS FALSE "))));

            List<Map<String, Object>> expiredSubscriptionTrackings = this.subscriptionTrackingService.getAll(
                    connection,
                    dataFilters,
                    Optional.of(Collections.emptyList()),
                    Optional.of(Collections.emptyList()));
            if (expiredSubscriptionTrackings.size() > 0) {
                List<Long> expiredSubscriptionTrackingIds = expiredSubscriptionTrackings.stream()
                        .map(v -> (Long) v.get("id")).collect(Collectors.toList());
                this.subscriptionTrackingService.deleteManyForever(connection, expiredSubscriptionTrackingIds);
            }

        } catch (Exception e) {
            if (connection != null) {
                try {
                    connection.rollback();
                    throw e;
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                    throw e;
                }
            }
            e.printStackTrace();
            throw e;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }

    }

    // @Scheduled(cron = "*/1 * * * * *")
    public void runEverySecond() {
        OffsetDateTime now = OffsetDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String formattedDate = now.format(formatter);
        System.out.println(formattedDate);
        System.out.println("This task runs every second.");
        // Add your task logic here
    }
}
