package com.bp.api.models;

import java.util.List;

import com.bp.api.models.projectors.AllowedIpProjector;
import com.bp.api.models.projectors.AllowedPayProjector;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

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
@JsonIgnoreProperties(ignoreUnknown = true)
public class JwtPayload {
    private String username;
    private String userAgent;
    private String ipAddress;
    private String apiKey;
    private List<AllowedIpProjector> allowedIps = List.of();
    private List<AllowedPayProjector> allowedPays = List.of();
}
