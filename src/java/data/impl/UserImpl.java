/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.UserDao;
import data.driver.MySQLDriver;
import data.utils.PasswordUtil;
import model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Cai dat UserDao (giu nguyen logic findUser cua project shopping mau:
 * neu emailphone chua "@" thi tim theo email, nguoc lai tim theo phone).
 * Mat khau KHONG luu dang chu thuong nua: insert/updatePassword bam bang
 * PasswordUtil (SHA-256 + salt) truoc khi luu; findUser tim theo email/phone
 * roi kiem tra bang PasswordUtil.verify. Tai khoan cu (mat khau chu thuong
 * trong DB) van dang nhap duoc va tu dong nang cap len dang hash o lan
 * dang nhap dau tien sau khi doi code.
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
            sql = "select * from users where email=?";
        else
            sql = "select * from users where phone=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, emailphone);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String phone = rs.getString("phone");
                String storedPass = rs.getString("password");
                String role = rs.getString("role");
                // Mat khau khong so sanh trong SQL nua (hash co salt nen moi
                // lan bam ra khac nhau): kiem tra bang PasswordUtil o day.
                if (!PasswordUtil.verify(password, storedPass)) {
                    return null;
                }
                // Tai khoan cu (mat khau chu thuong): nang cap len dang hash
                // ngay trong lan dang nhap nay; lan sau kiem tra theo dang moi.
                if (!PasswordUtil.isHashed(storedPass)) {
                    updatePassword(id, password);
                }
                return new User(id, name, email, phone, storedPass, role);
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
            // Bam mat khau truoc khi luu, khong luu chu thuong vao DB.
            sttm.setString(4, PasswordUtil.hash(user.getPassword()));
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
            // Bam mat khau moi truoc khi luu.
            sttm.setString(1, PasswordUtil.hash(newPassword));
            sttm.setInt(2, id);
            return sttm.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    @Override
    public List<User> findAll() {
        List<User> lstUser = new ArrayList<>();
        if (con == null) {
            return lstUser;
        }
        String sql = "select * from users";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lstUser.add(new User(rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("phone"),
                        rs.getString("password"), rs.getString("role")));
            }
        } catch (SQLException ex) {
            System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstUser;
    }
}
