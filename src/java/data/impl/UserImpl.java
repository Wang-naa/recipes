/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.UserDao;
import data.driver.MySQLDriver;
import model.User;
import java.sql.*;

/**
 * Cai dat UserDao (giu nguyen logic findUser cua project shopping mau:
 * neu emailphone chua "@" thi tim theo email, nguoc lai tim theo phone).
 */
public class UserImpl implements UserDao {
    Connection con = MySQLDriver.getConnection();

    @Override
    public User findUser(String emailphone, String password) {
        if (emailphone == null || password == null) {
            return null;
        }
        if (con == null) {
            return null;
        }
        String sql;
        if (emailphone.contains("@"))
            sql = "select * from users where email=? and password=?";
        else
            sql = "select * from users where phone=? and password=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, emailphone);
            sttm.setString(2, password);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String phone = rs.getString("phone");
                String pass = rs.getString("password");
                String role = rs.getString("role");
                return new User(id, name, email, phone, pass, role);
            }
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
}
