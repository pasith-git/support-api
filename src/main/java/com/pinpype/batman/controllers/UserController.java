package com.pinpype.batman.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.models.User;
import com.pinpype.batman.services.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@RestController()
@RequestMapping("${api-prefix}/users")
@Validated
public class UserController {

        @Autowired
        private UserService userService;

        @GetMapping
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response)
                        throws Exception {

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                List<Object> data = this.userService.getAll(dataFilters, Optional.of(List.of()),
                                Optional.of(List.of()));

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setTimestamp()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setData(data)
                                .getResponse());
        }

        @PostMapping
        public ResponseEntity<Map<String, Object>> createOne(HttpServletRequest request, HttpServletResponse response,
                        @Valid @RequestBody CreateUserDto createDto) throws Exception {

                User createdUser = this.userService.createOne(createDto);

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setTimestamp()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                .setData(createdUser.getDynamicProperties())
                                .getResponse());
        }

        @PutMapping("/{id}")
        public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
                        @RequestBody UpdateUserDto updateUserDto) throws Exception {
                User user = userService.updateOne(id, updateUserDto);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                .setData(user.getDynamicProperties())
                                .getResponse());
        }

        @DeleteMapping("/{id}/forever")
        public ResponseEntity<Map<String, Object>> deleteForever(HttpServletRequest request, @PathVariable Long id)
                        throws Exception {

                User user = userService.deleteOne(id);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.DELETED_SUCCESSFULLY)
                                .setData(user.getDynamicProperties())
                                .getResponse());
        }

}