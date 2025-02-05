package com.bp.billWeb.services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

@Service
public class DailyTaskService {

    // @Scheduled(cron = "*/1 * * * * *")
    public void runEverySecond() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String formattedDate = now.format(formatter);
        System.out.println(formattedDate);
        System.out.println("This task runs every second.");
    }
}
