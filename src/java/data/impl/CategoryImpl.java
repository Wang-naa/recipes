/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.CategoryDao;
import data.driver.MySQLDriver;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;
import model.Category;

/**
 * Cai dat CategoryDao. Khac voi ban mau (de trong insert/delete/update/find),
 * ban nay cai dat day du bang PreparedStatement that.
 */
public class CategoryImpl implements CategoryDao {
    Connection con = MySQLDriver.getConnection();

    @Override
    public List<Category> findAll() {
        List<Category> lstCategory = new ArrayList<>();
        if (con == null) {
            return lstCategory;
        }
        String str = "select * from categories";
        try {
            PreparedStatement sttm = con.prepareStatement(str);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                lstCategory.add(new Category(id, name));
            }
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstCategory;
    }

    @Override
    public void insert(String name) {
        if (con == null) {
            return;
        }
        String sql = "insert into categories(name) values(?)";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, name);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public void delete(int id) {
        if (con == null) {
            return;
        }
        String sql = "delete from categories where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public void update(int id, String newName) {
        if (con == null) {
            return;
        }
        String sql = "update categories set name=? where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setString(1, newName);
            sttm.setInt(2, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public Category find(int id) {
        if (con == null) {
            return null;
        }
        String sql = "select * from categories where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                return new Category(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException ex) {
            System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
}
