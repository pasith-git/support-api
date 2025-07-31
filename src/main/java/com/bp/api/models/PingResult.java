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
public class PingResult {
    private String name;
    private String ip;
    private boolean reachable;
    private long responseTime;

    public PingResult(String name, String ip) {
        this.name = name;
        this.ip = ip;
    }
}
