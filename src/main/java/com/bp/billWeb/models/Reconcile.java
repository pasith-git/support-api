package com.bp.billWeb.models;

import java.math.BigDecimal;
import java.math.BigInteger;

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
public class Reconcile {
    private BigInteger trxno;
    private BigDecimal txamt;
    private String cusid;
    private String custype;
    private String txtime;
    private String pvdid;
    private String fileName;
    private String status;
    private Object description;
    private String resCode;
    private String resDes;
}
