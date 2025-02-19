package com.bp.billWeb.models.billPay;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BillPayResponse {
    @JsonProperty("rseCode")
    private String resCode;
    @JsonProperty("resMessage")
    private String resMessage;
}
