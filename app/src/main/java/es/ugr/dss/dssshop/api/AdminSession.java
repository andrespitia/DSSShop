package es.ugr.dss.dssshop.api;


//solo en memoria mientras la app esta   abierta.

public final class AdminSession {

    private static String authHeader;
    private static String username;

    private AdminSession() {
    }

    public static void login(String user, String header) {
        username = user;
        authHeader = header;
    }

    public static void logout() {
        username = null;
        authHeader = null;
    }

    public static boolean isLoggedIn() { return authHeader != null; }
    public static String getAuthHeader() { return authHeader; }
    public static String getUsername() { return username; }
}