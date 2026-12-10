/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.CamXucDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Cai dat CamXucDao. 3 loai cam xuc: "ngon" 😋, "yeu" ❤️, "tuyet" 👏.
 * Rang buoc 1 nguoi / 1 mon / 1 cam xuc do UNIQUE (id_recipe, id_user)
 * trong DB giu, khong phai do code nho.
 */
public class CamXucImpl implements CamXucDao {
    Connection con = MySQLDriver.getConnection();

    @Override
    public Map<String, Integer> getCounts(int id_recipe) {
        // Khoi tao san 0 cho ca 3 loai de JSP hien "0" thay vi trong.
        Map<String, Integer> counts = new HashMap<>();
        counts.put("ngon", 0);
        counts.put("yeu", 0);
        counts.put("tuyet", 0);
        if (con == null) {
            return counts;
        }
        String sql = "select loai, count(*) as n from cam_xuc where id_recipe=? group by loai";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_recipe);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                String loai = rs.getString("loai");
                // Chi nhan 3 loai hop le (CHECK trong DB da chan loai la).
                if (counts.containsKey(loai)) {
                    counts.put(loai, rs.getInt("n"));
                }
            }
        } catch (SQLException ex) {
            System.getLogger(CamXucImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return counts;
    }

    @Override
    public String findLoai(int id_recipe, int id_user) {
        if (con == null) {
            return null;
        }
        String sql = "select loai from cam_xuc where id_recipe=? and id_user=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_recipe);
            sttm.setInt(2, id_user);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                return rs.getString("loai");
            }
        } catch (SQLException ex) {
            System.getLogger(CamXucImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    @Override
    public String react(int id_recipe, int id_user, String loai) {
        if (con == null) {
            return null;
        }
        // Chi nhan 3 loai hop le; loai la thi khong lam gi (servlet cung
        // da kiem tra truoc, day la lop phong thu thu hai).
        if (!"ngon".equals(loai) && !"yeu".equals(loai) && !"tuyet".equals(loai)) {
            return findLoai(id_recipe, id_user);
        }
        String cur = findLoai(id_recipe, id_user);
        try {
            if (cur != null && cur.equals(loai)) {
                // Bam lai dung cam xuc da chon -> bo cam xuc (xoa dong).
                PreparedStatement sttm = con.prepareStatement(
                        "delete from cam_xuc where id_recipe=? and id_user=?");
                sttm.setInt(1, id_recipe);
                sttm.setInt(2, id_user);
                sttm.execute();
                return null;
            }
            if (cur == null) {
                // Chua bam gi -> them dong moi.
                PreparedStatement sttm = con.prepareStatement(
                        "insert into cam_xuc (id_recipe, id_user, loai) values (?, ?, ?)");
                sttm.setInt(1, id_recipe);
                sttm.setInt(2, id_user);
                sttm.setString(3, loai);
                sttm.execute();
            } else {
                // Da bam loai khac -> doi sang loai moi (cap nhat dong cu,
                // khong tao dong moi nho UNIQUE giu 1 dong / nguoi / mon).
                PreparedStatement sttm = con.prepareStatement(
                        "update cam_xuc set loai=?, ngay_tao=current_timestamp where id_recipe=? and id_user=?");
                sttm.setString(1, loai);
                sttm.setInt(2, id_recipe);
                sttm.setInt(3, id_user);
                sttm.execute();
            }
            return loai;
        } catch (SQLException ex) {
            System.getLogger(CamXucImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return cur;
        }
    }
}
