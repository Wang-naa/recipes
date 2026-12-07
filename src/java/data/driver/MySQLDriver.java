/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.driver;

import data.utils.Constants;
import java.sql.*;

/**
 * Mo ket noi MySQL (giu nguyen cau truc nhu project shopping mau).
 * Dung driver class moi cua Connector/J 8/9: "com.mysql.cj.jdbc.Driver".
 * Driver cu da bi loai bo khoi Connector/J 8+ nen khong dung nua.
 * Neu khong tim thay driver thi ghi log va tra ve null (nhu ban mau).
 */
public class MySQLDriver {
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try {
                return DriverManager.getConnection(Constants.DB_URL, Constants.USER, Constants.PASS);
            } catch (SQLException ex) {
                System.getLogger(MySQLDriver.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        } catch (ClassNotFoundException ex) {
            System.getLogger(MySQLDriver.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
}
