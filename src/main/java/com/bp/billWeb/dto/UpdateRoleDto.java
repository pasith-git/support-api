package com.bp.billWeb.dto;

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
public class UpdateRoleDto {
    private String name;

    private String description;
    private Boolean isDeleted;

    private Boolean clearDescription;

}