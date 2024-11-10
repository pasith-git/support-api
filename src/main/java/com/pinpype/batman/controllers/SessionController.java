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
import com.pinpype.batman.dto.CreateSessionDto;
import com.pinpype.batman.dto.UpdateSessionDto;
import com.pinpype.batman.helpers.MessageHelper;
import com.pinpype.batman.helpers.query.DataFilter;
import com.pinpype.batman.models.Session;
import com.pinpype.batman.services.SessionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@RestController()
@RequestMapping("${api-prefix}/sessions")
@Validated
public class SessionController {

        @Autowired
        private SessionService sessionService;

        @GetMapping
        public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request, HttpServletResponse response)
                        throws Exception {

                List<DataFilter> dataFilters = new ArrayList<DataFilter>();

                List<Map<String, Object>> data = this.sessionService.getAll(dataFilters);

                Long totalCount = sessionService.getCount(dataFilters);

                response.addHeader("X-total-length", totalCount.toString());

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
                        @Valid @RequestBody CreateSessionDto createDto) throws Exception {

                Session createdSession = this.sessionService.createOne(createDto);

                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setTimestamp()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.CREATED_SUCCESSFULLY)
                                .setData(createdSession.getDynamicProperties())
                                .getResponse());
        }

        @PutMapping("/{id}")
        public ResponseEntity<Map<String, Object>> updateOne(HttpServletRequest request, @PathVariable Long id,
                        @RequestBody UpdateSessionDto updateSessionDto) throws Exception {
                Session data = sessionService.updateOne(id, updateSessionDto);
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

                sessionService.deleteOneForever(id);
                return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                                .setMethod(request.getMethod())
                                .setPath(request.getRequestURI())
                                .setStatus(HttpStatus.OK)
                                .setMessage(MessageHelper.DELETED_SUCCESSFULLY)
                                .getResponse());
        }

}