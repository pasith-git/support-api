package com.bp.api.services;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bp.api.helpers.LaoCoverteringHelper;
import com.bp.api.helpers.StringHelper;

import oracle.jdbc.OracleTypes;

@Service
public class BpService {
    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private LaoCoverteringHelper laoCoverteringHelper;

    public String SP_BPAY_CHECK_XREF_DUPLICATE(Connection connection, String exSource, String xRef, String action)
            throws Exception {

        String data = null;

        try (CallableStatement ps = connection
                .prepareCall(String.format("CALL BPAY_WEB.SP_BPAY_CHECK_XREF_DUPLICATE(%s)",
                        StringHelper.generatePlaceholders("?", 4)))) {
            ps.setObject(1, exSource);
            ps.setObject(2, xRef);
            ps.setObject(3, action);
            ps.registerOutParameter(4, OracleTypes.NVARCHAR);
            try (ResultSet resultSet = ps.executeQuery()) {
                data = ps.getNString(4);
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public String SP_VILIDATE_EXSOURCE(Connection connection, String exSource)
            throws Exception {

        String data = null;

        try (CallableStatement ps = connection
                .prepareCall(String.format("CALL BPAY_WEB.SP_VILIDATE_EXSOURCE(%s)",
                        StringHelper.generatePlaceholders("?", 2)))) {
            ps.setObject(1, exSource);
            ps.registerOutParameter(2, OracleTypes.VARCHAR);
            try (ResultSet resultSet = ps.executeQuery()) {
                data = ps.getNString(2);
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public Map<String, Object> SP_GET_PROVIDER_CODE(Connection connection, String providerCode)
            throws Exception {

        Map<String, Object> data = new HashMap<>();

        try (CallableStatement ps = connection
                .prepareCall(String.format("CALL BPDB.SP_GET_PROVIDER_CODE(%s)",
                        StringHelper.generatePlaceholders("?", 2)))) {
            ps.setObject(1, providerCode);
            ps.registerOutParameter(2, OracleTypes.CURSOR);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSet innerRs = (ResultSet) ps.getObject(2);
                while (innerRs.next()) {
                    data.put("cod_inst_id", innerRs.getString("cod_inst_id"));
                    data.put("acct_no", innerRs.getString("acct_no"));
                    data.put("acct_ccy", innerRs.getString("acct_ccy"));
                    data.put("acct_type", innerRs.getString("acct_type"));
                }
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

    public Map<String, Object> SP_BAL_INQ_DATE(Connection connection, String consumerNo, String providerCode)
            throws Exception {

        Map<String, Object> data = new HashMap<>();

        try (CallableStatement ps = connection
                .prepareCall(String.format("CALL BPDB.SP_BAL_INQ_DATE(%s)",
                        StringHelper.generatePlaceholders("?", 8)))) {
            ps.setObject(1, consumerNo);
            ps.setObject(2, providerCode);
            ps.registerOutParameter(3, OracleTypes.VARCHAR);
            ps.registerOutParameter(4, OracleTypes.DECIMAL);
            ps.registerOutParameter(5, OracleTypes.DECIMAL);
            ps.registerOutParameter(6, OracleTypes.VARCHAR);
            ps.registerOutParameter(7, OracleTypes.VARCHAR);
            ps.registerOutParameter(8, OracleTypes.VARCHAR);
            try (ResultSet rs = ps.executeQuery()) {
                data.put("accountNo", ps.getString(3));
                data.put("billAmount", ps.getBigDecimal(4));
                data.put("outStanding", ps.getBigDecimal(5));
                data.put("consumerName",
                        laoCoverteringHelper.otToLaos(ps.getString(6)).trim().replaceAll("\\s{2,}", " "));
                data.put("address", laoCoverteringHelper.otToLaos(ps.getString(7)).trim().replaceAll("\\s{2,}", " "));
                data.put("billDate", ps.getString(8));
            } catch (Exception e) {
                throw e;
            }
        } catch (Exception e) {
            throw e;
        }

        return data;

    }

}
