package com.bp.billWeb.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CallProcedureDto {
    @JsonProperty("xRef")
    private Object xRef;
    private Map<String, Object> parameters;
    private String procedure;
}
