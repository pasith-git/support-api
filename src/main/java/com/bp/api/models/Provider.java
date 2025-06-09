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
public class Provider {
    private String codInstId;
    private String providerCode;
    private String acctNo;
    private String acctCcy;
    private String acctType;
    private String connectMode;

}
