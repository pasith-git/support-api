package com.bp.billWeb.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.bp.billWeb.builders.ResponseBuilder;
import com.bp.billWeb.dto.bill.DownloadTelecomZip;
import com.bp.billWeb.dto.billReconcile.CheckIncorrectDataDto;
import com.bp.billWeb.dto.billReconcile.CheckTelecomDataDto;
import com.bp.billWeb.dto.billReconcile.CheckTelecomPendingDataDto;
import com.bp.billWeb.dto.billReconcile.CheckUploadedFileDto;
import com.bp.billWeb.dto.billReconcile.MarkTelecomDto;
import com.bp.billWeb.filter.WithAuthentication;
import com.bp.billWeb.services.BillService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("${api-prefix}")
@Validated
public class BillController {

    private final Long MAX_FILE_SIZE = (long) 20 * 1024 * 1024;

    @Autowired
    private BillService billService;

    @PostMapping("/reconciles/incorrect-data")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getIncorrectData(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody CheckIncorrectDataDto inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.getIncorrectData(inputDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/reconciles/telecom-data")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getTelecomData(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody CheckTelecomDataDto inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.getTelecomData(inputDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/reconciles/mark-as-success")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> markAsSuccess(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody MarkTelecomDto[] inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.markTelecomAsSuccess(inputDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/reconciles/mark-as-refund")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> markAsRefund(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody MarkTelecomDto[] inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.markTelecomAsRefund(inputDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/reconciles/telecom-pending-data")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getTelecomPendingData(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody CheckTelecomPendingDataDto inputDto) throws Exception {
        try {
            Map<String, Object> data = this.billService.getTelecomPendingData(inputDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/reconciles/uploaded-files")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> getUploadedFiles(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody CheckUploadedFileDto inputDto) throws Exception {
        try {
            List<Map<String, Object>> data = this.billService.getUploadedFileData(inputDto);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/reconciles/import-files")
    @WithAuthentication
    public ResponseEntity<Map<String, Object>> importFiles(HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam("provider") String provider, @RequestParam("file") MultipartFile file)
            throws Exception {
        try {
            Boolean data = this.billService.importFiles(provider, file);

            return ResponseEntity.status(HttpStatus.OK).body(new ResponseBuilder()
                    .setTimestamp()
                    .setMethod(request.getMethod())
                    .setPath(request.getRequestURI())
                    .setStatus(HttpStatus.OK)
                    .setData(data)
                    .getResponse());

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }

    @PostMapping("/telecom/download-zip")
    @WithAuthentication
    public ResponseEntity<byte[]> telecomDownloadZip(HttpServletRequest request,
            HttpServletResponse response,
            @Valid @RequestBody DownloadTelecomZip inputDto)
            throws Exception {
        try {

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(MediaType.valueOf("application/zip"));
            responseHeaders.setContentDispositionFormData("attachment", "file.zip");

            return ResponseEntity.status(HttpStatus.OK).headers(responseHeaders)
                    .body((byte[]) this.billService.downloadTelecomZip(inputDto).get("content"));

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        } finally {
            ;
        }

    }
}