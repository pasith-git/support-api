package com.bp.billWeb.models.billRegister;

import java.util.Map;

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
public class CallProcedureResponse extends BillRegisterResponse {
    private Map<String, Object> data;
}
