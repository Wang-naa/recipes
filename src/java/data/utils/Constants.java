/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.utils;

/**
 * Cau hinh ket noi MySQL.
 * - Chay local (XAMPP): khong can dat bien moi truong, mac dinh la
 *   localhost:3306/recipes, user root, pass rong.
 * - Chay tren Railway (deploy): dat bien moi truong cho dich vu web, 1 trong 2 cach:
 *   (a) DB_URL (JDBC day du), DB_USER, DB_PASS, hoac
 *   (b) MYSQLHOST, MYSQLPORT, MYSQLUSER, MYSQLPASSWORD (Railway tu cap khi
 *       them MySQL template; tham chieu sang dich vu web).
 *   Cung ho tro DATABASE_URL dang mysql://user:pass@host:port/db (Railway cap).
 *   Database luon la "recipes" (recipes.sql tu tao database nay).
 * Tham so de tranh loi thuong gap tren MySQL 8 / XAMPP:
 * - useSSL=false: tat SSL (MySQL XAMPP khong cau hinh chung chi SSL).
 * - serverTimezone=Asia/Ho_Chi_Minh: tranh loi "The server time zone value ... is unrecognized".
 * - allowPublicKeyRetrieval=true: cho phep dang nhap caching_sha2_password (mac dinh cua MySQL 8).
 */
public class Constants {
    public static final String DB_URL = dbUrl();
    public static final String USER = dbUser();
    public static final String PASS = dbPass();

    private static String env(String name, String def) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? def : v;
    }

    private static String jdbc(String hostPort) {
        return "jdbc:mysql://" + hostPort + "/recipes?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true";
    }

    private static String dbUrl() {
        String url = System.getenv("DB_URL");
        if (url != null && !url.isEmpty()) return url;
        String host = System.getenv("MYSQLHOST");
        if (host != null && !host.isEmpty()) {
            return jdbc(host + ":" + env("MYSQLPORT", "3306"));
        }
        String durl = System.getenv("DATABASE_URL");
        if (durl != null && durl.startsWith("mysql://")) {
            String hp = hostPort(durl);
            if (hp != null) return jdbc(hp);
        }
        return jdbc("localhost:3306");
    }

    private static String dbUser() {
        String u = System.getenv("DB_USER");
        if (u != null && !u.isEmpty()) return u;
        String durl = System.getenv("DATABASE_URL");
        if (durl != null && durl.startsWith("mysql://")) {
            String user = userPass(durl, true);
            if (user != null) return user;
        }
        return env("MYSQLUSER", "root");
    }

    private static String dbPass() {
        String p = System.getenv("DB_PASS");
        if (p != null && !p.isEmpty()) return p;
        String durl = System.getenv("DATABASE_URL");
        if (durl != null && durl.startsWith("mysql://")) {
            String pass = userPass(durl, false);
            if (pass != null) return pass;
        }
        return env("MYSQLPASSWORD", "");
    }

    // mysql://user:pass@host:port/db -> "host:port"
    private static String hostPort(String durl) {
        try {
            String s = durl.substring("mysql://".length());
            int at = s.lastIndexOf('@');
            String rest = (at >= 0) ? s.substring(at + 1) : s;
            int slash = rest.indexOf('/');
            return (slash >= 0) ? rest.substring(0, slash) : rest;
        } catch (Exception e) {
            return null;
        }
    }

    // mysql://user:pass@host:port/db -> user (layUser=true) hoac pass (layUser=false)
    private static String userPass(String durl, boolean layUser) {
        try {
            String s = durl.substring("mysql://".length());
            int at = s.lastIndexOf('@');
            if (at < 0) return null;
            String up = s.substring(0, at);
            int colon = up.indexOf(':');
            if (layUser) {
                return (colon >= 0) ? up.substring(0, colon) : up;
            }
            return (colon >= 0) ? up.substring(colon + 1) : "";
        } catch (Exception e) {
            return null;
        }
    }
}
