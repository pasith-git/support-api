package com.bp.billWeb.models.projectors;

import com.bp.billWeb.helpers.StringHelper;
import com.bp.billWeb.models.Session;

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
public class SessionProjector extends Session {

    private String authToken;
    private String refreshToken;

    public String getAuthToken() {
        return StringHelper.maskAfterUnderscore(authToken);
    }

    public String getRefreshToken() {
        return StringHelper.maskAfterUnderscore(refreshToken);
    }

}
