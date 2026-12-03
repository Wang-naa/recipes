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

    @Override
    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        if (con == null) {
            return null;
        }
        String sql = "select * from users where email=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, email);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String em = rs.getString("email");
                String phone = rs.getString("phone");
                String pass = rs.getString("password");
                String role = rs.getString("role");
                return new User(id, name, em, phone, pass, role);
            }
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    @Override
    public boolean insert(User user) {
        if (user == null) {
            return false;
        }
        if (con == null) {
            return false;
        }
        String sql = "insert into users(name, email, phone, password, role) values(?,?,?,?,?)";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, user.getName());
            sttm.setString(2, user.getEmail());
            sttm.setString(3, user.getPhone());
            sttm.setString(4, user.getPassword());
            sttm.setString(5, user.getRole());
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    @Override
    public boolean updatePassword(int id, String newPassword) {
        if (newPassword == null) {
            return false;
        }
        if (con == null) {
            return false;
        }
        String sql = "update users set password=? where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, newPassword);
            sttm.setInt(2, id);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
}
