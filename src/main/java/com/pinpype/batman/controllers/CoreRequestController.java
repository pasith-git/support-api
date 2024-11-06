package com.pinpype.batman.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pinpype.batman.builders.ResponseBuilder;
import com.pinpype.batman.dto.CreateUserDto;
import com.pinpype.batman.dto.UpdateUserDto;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.models.User;
import com.pinpype.batman.services.CoreRequestService;
import com.pinpype.batman.services.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@RestController()
@RequestMapping("${api-prefix}/core-requests")
@Validated
public class CoreRequestController {

    @Autowired
    private CoreRequestService coreRequestService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        List<Map<String, Object>> data = this.coreRequestService.getAll();

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                .setTimestamp()
                .setMethod(request.getMethod())
                .setPath(request.getRequestURI())
                .setStatus(HttpStatus.OK)
                .setData(data)
                .getResponse());
    }

}