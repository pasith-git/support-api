package com.bp.billWeb.dto;

import com.bp.billWeb.dto.validators.Trimmed;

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
public class UpdateMenuDto {
    @Trimmed
    private String title;

    @Trimmed
    private String icon;

    @Trimmed
    private String url;

    private Integer orderNumber;

    private Long parentId;

    private Long roleId;

    private Boolean isDeleted = false;
    private Boolean isActive = true;

    private Boolean clearIcon = false;
    private Boolean clearUrl = false;
    private Boolean clearParent = false;
    private Boolean clearRole = false;
}
