package com.pinpype.batman.controllers;

import java.util.ArrayList;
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
import com.pinpype.batman.dto.CreateRoleDto;
import com.pinpype.batman.dto.UpdateRoleDto;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.models.Role;
import com.pinpype.batman.services.RoleService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@RestController()
@RequestMapping("${api-prefix}/roles")
@Validated
public class RoleController {

        @Autowired
        private RoleService roleService;

        @GetMapping
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response)
                        throws Exception {

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                List<Map<String, Object>> data = this.roleService.getAll(dataFilters);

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
                        @Valid @RequestBody CreateRoleDto createDto) throws Exception {

                Role createdRole = this.roleService.createOne(createDto);

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setTimestamp()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                .setData(createdRole.getDynamicProperties())
                                .getResponse());
        }

        @PutMapping("/{id}")
        public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
                        @RequestBody UpdateRoleDto updateRoleDto) throws Exception {
                Role data = roleService.updateOne(id, updateRoleDto);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.UPDATED_SUCCESSFULLY)
                                .setData(data.getDynamicProperties())
                                .getResponse());
        }

        @DeleteMapping("/{id}/forever")
        public ResponseEntity<Map<String, Object>> deleteForever(HttpServletRequest request, @PathVariable Long id)
                        throws Exception {

                Role data = roleService.deleteOne(id);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.DELETED_SUCCESSFULLY)
                                .setData(data.getDynamicProperties())
                                .getResponse());
        }

}