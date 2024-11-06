package com.pinpype.batman.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.helpers.query.DataTypeFilter;
import com.pinpype.batman.services.CoreRequestService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController()
@RequestMapping("${api-prefix}/core-requests")
@Validated
public class CoreRequestController {

    @Autowired
    private CoreRequestService coreRequestService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        List<DataFilter> dataFilters = new ArrayList<DataFilter>();

        dataFilters.add(new DataFilter("limit", "limit", DataTypeFilter.LIMIT,
                Optional.of("10")));

        List<Map<String, Object>> data = this.coreRequestService.getAll(dataFilters);

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData(data)
                .getResponse());
    }

}