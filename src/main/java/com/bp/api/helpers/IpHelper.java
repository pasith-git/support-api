package com.bp.api.helpers;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class IpHelper {

    public static String getServerIp() {
        try {
            InetAddress inetAddress = InetAddress.getLocalHost();
            return inetAddress.getHostAddress();
        } catch (UnknownHostException e) {
            return "Unknown";
        }
    }

    public static boolean isLocalhost(String ip) {
        return ip.equals("127.0.0.1") || ip.equals("::1") || ip.equals("0:0:0:0:0:0:0:1");
    }
}
