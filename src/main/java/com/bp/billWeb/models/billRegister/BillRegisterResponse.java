package com.bp.billWeb.models.billRegister;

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
public class BillRegisterResponse {
    @JsonProperty("responseCode")
    private String responseCode;
    @JsonProperty("responseDesc")
    private String responseDesc;
    private Boolean status;
    private String error;
    private String debugMode;
}
