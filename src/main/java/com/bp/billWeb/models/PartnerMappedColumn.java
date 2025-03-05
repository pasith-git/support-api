package com.bp.billWeb.models;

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
public class PartnerMappedColumn {
    private Integer id;
    private String partnerName;
    private String columnName;
    private String mappedColumnName;
    private String columnFormatValue;
    private String columnFormatType;
}
