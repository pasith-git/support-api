package com.bp.api.models;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PaymentDetail {
    @Getter
    private String xref;
    @Getter
    private String consumerNo;
    @Getter
    private String isReverse;
    @Getter
    private String providerCode;
    @Getter
    private String consumerName;

    @Getter
    private String statementBillNo;
    @Getter
    private BigInteger offsetAmt;

    @JsonProperty("date_log")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.S", shape = JsonFormat.Shape.STRING)
    private LocalDateTime _dateLog;

    public String getDateLog() {
        return _dateLog.toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    @JsonProperty("jrn_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.S", shape = JsonFormat.Shape.STRING)
    private LocalDateTime _jrnDate;

    public String getJrnDate() {
        return _jrnDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    public String getStatus() {
        return isReverse == "Y" ? "3" : "5";
    }

}
