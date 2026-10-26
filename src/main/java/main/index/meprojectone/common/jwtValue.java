package main.index.meprojectone.common;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class jwtValue {

//    @Value(value = "${jwt-ps.u-acc-ps}")
    private static String UserValueAccess;

//    @Value("${jwt-ps.u-re-ps}")
    private static String UserValueRefresh;

//    @Value("${jwt-ps.a-acc-ps}")
    private static String AdminValueAccess;

//    @Value("${jwt-ps.a-re-ps}")
    private static String AdminValueRefresh;

//    @Value("${jwt-ps.acc-ttl}")
    private static Long AccessTTl;

//    @Value("${jwt-ps.re-ttl}")
    private static Long RefreshTTl;


    public static String getUserValueAccess() {
        return UserValueAccess;
    }

    @Value(value = "${jwt-ps.u-acc-ps}")
    public void setUserValueAccess(String userValueAccess) {
        UserValueAccess = userValueAccess;
    }

    public static String getUserValueRefresh() {
        return UserValueRefresh;
    }

    @Value("${jwt-ps.u-re-ps}")
    public void setUserValueRefresh(String userValueRefresh) {
        UserValueRefresh = userValueRefresh;
    }

    public static String getAdminValueAccess() {
        return AdminValueAccess;
    }

    @Value("${jwt-ps.a-acc-ps}")
    public void setAdminValueAccess(String adminValueAccess) {
        AdminValueAccess = adminValueAccess;
    }

    public static String getAdminValueRefresh() {
        return AdminValueRefresh;
    }

    @Value("${jwt-ps.a-re-ps}")
    public void setAdminValueRefresh(String adminValueRefresh) {
        AdminValueRefresh = adminValueRefresh;
    }

    public static Long getAccessTTl() {
        return AccessTTl;
    }

    @Value("${jwt-ps.acc-ttl}")
    public void setAccessTTl(Long accessTTl) {
        AccessTTl = accessTTl;
    }

    public static Long getRefreshTTl() {
        return RefreshTTl;
    }

    @Value("${jwt-ps.re-ttl}")
    public void setRefreshTTl(Long refreshTTl) {
        RefreshTTl = refreshTTl;
    }
}
