package com.bp.api.models;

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
public class RestApi {
    private String providerCode;
    private String providerGroup;
    private String method;
    private String url;
    private String status;
    private String functions;
    private String source;
}
