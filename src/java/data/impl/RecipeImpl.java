/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.impl;

import data.dao.RecipeDao;
import data.driver.MySQLDriver;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;
import model.Recipe;

/**
 * Cai dat RecipeDao. Anh xa tu ProductImpl cua project shopping mau:
 * bang products -> recipes, price -> time, quantity -> servings,
 * them difficulty, description, ingredients, steps.
 */
public class RecipeImpl implements RecipeDao {
    Connection con = MySQLDriver.getConnection();

    // Map 1 dong ResultSet sang doi tuong Recipe (dung chung cho findAll/find/...).
    private Recipe mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int id_category = rs.getInt("id_category");
        // NULL trong DB -> getInt tra 0 = mon mau cua web, khong co chu.
        int id_user = rs.getInt("id_user");
        String image = rs.getString("image");
        String name = rs.getString("name");
        int time = rs.getInt("time");
        int servings = rs.getInt("servings");
        String difficulty = rs.getString("difficulty");
        String description = rs.getString("description");
        String ingredients = rs.getString("ingredients");
        String steps = rs.getString("steps");
        boolean status = rs.getBoolean("status");
        int luot_xem = rs.getInt("luot_xem");
        return new Recipe(id, id_category, id_user, image, name, time, servings, difficulty, description, ingredients, steps, status, luot_xem);
    }

    @Override
    public List<Recipe> findAll() {
        List<Recipe> lstRecipe = new ArrayList<>();
        if (con == null) {
            return lstRecipe;
        }
        String sql = "select * from recipes";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lstRecipe.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstRecipe;
    }

    @Override
    public Recipe find(int id) {
        if (con == null) {
            return null;
        }
        String sql = "select * from recipes where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }

    @Override
    public List<Recipe> findByCategory(int id_category) {
        List<Recipe> lstRecipe = new ArrayList<>();
        if (con == null) {
            return lstRecipe;
        }
        String sql = "select * from recipes where id_category=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_category);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lstRecipe.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstRecipe;
    }

    @Override
    public List<Recipe> search(String keyword) {
        List<Recipe> lstRecipe = new ArrayList<>();
        if (con == null || keyword == null) {
            return lstRecipe;
        }
        String sql = "select * from recipes where name like ? or description like ? or ingredients like ?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            String pattern = "%" + keyword + "%";
            sttm.setString(1, pattern);
            sttm.setString(2, pattern);
            sttm.setString(3, pattern);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lstRecipe.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstRecipe;
    }

    @Override
    public void insert(int id_category, int id_user, String image, String name, int time, int servings, String difficulty, String description, String ingredients, String steps, boolean status) {
        if (con == null) {
            return;
        }
        String sql = "insert into recipes(id_category, id_user, image, name, time, servings, difficulty, description, ingredients, steps, status) values(?,?,?,?,?,?,?,?,?,?,?)";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_category);
            if (id_user == 0) {
                sttm.setNull(2, java.sql.Types.INTEGER);
            } else {
                sttm.setInt(2, id_user);
            }
            sttm.setString(3, image);
            sttm.setString(4, name);
            sttm.setInt(5, time);
            sttm.setInt(6, servings);
            sttm.setString(7, difficulty);
            sttm.setString(8, description);
            sttm.setString(9, ingredients);
            sttm.setString(10, steps);
            sttm.setBoolean(11, status);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public void delete(int id, int id_user) {
        if (con == null) {
            return;
        }
        // Chi xoa khi dung la mon cua id_user do dang; mon mau (id_user NULL)
        // khong khop dieu kien nay nen khong bao gio bi xoa.
        String sql = "delete from recipes where id=? and id_user=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.setInt(2, id_user);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public void deleteAny(int id) {
        if (con == null) {
            return;
        }
        // CHI Admin moi goi ham nay (AdminServlet da kiem tra role truoc);
        // xoa theo id, khong dieu kien id_user, nen ca mon mau
        // (id_user NULL) cung xoa duoc.
        String sql = "delete from recipes where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public void update(Recipe recipe) {
        if (con == null || recipe == null) {
            return;
        }
        // Chi sua khi dung la mon cua id_user do dang (giong delete); mon mau
        // (id_user NULL) khong khop dieu kien nay nen khong ai sua duoc.
        String sql = "update recipes set id_category=?, image=?, name=?, time=?, servings=?, difficulty=?, description=?, ingredients=?, steps=? where id=? and id_user=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, recipe.getId_category());
            sttm.setString(2, recipe.getImage());
            sttm.setString(3, recipe.getName());
            sttm.setInt(4, recipe.getTime());
            sttm.setInt(5, recipe.getServings());
            sttm.setString(6, recipe.getDifficulty());
            sttm.setString(7, recipe.getDescription());
            sttm.setString(8, recipe.getIngredients());
            sttm.setString(9, recipe.getSteps());
            sttm.setInt(10, recipe.getId());
            sttm.setInt(11, recipe.getId_user());
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public void updateStatus(int id, boolean status) {
        if (con == null) {
            return;
        }
        // CHI Admin moi goi ham nay (AdminServlet da kiem tra role truoc);
        // doi status theo id, khong dieu kien id_user.
        String sql = "update recipes set status=? where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setBoolean(1, status);
            sttm.setInt(2, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public List<Recipe> findByUser(int id_user) {
        List<Recipe> lstRecipe = new ArrayList<>();
        if (con == null) {
            return lstRecipe;
        }
        String sql = "select * from recipes where id_user=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lstRecipe.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstRecipe;
    }

    @Override
    public void tangLuotXem(int id) {
        if (con == null) {
            return;
        }
        // Cong truc tiep trong SQL (luot_xem = luot_xem + 1) de 2 nguoi
        // mo cung luc khong lam mat luot cua nhau (doc roi cong o Java
        // se bi ghi de).
        String sql = "update recipes set luot_xem = luot_xem + 1 where id=?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id);
            sttm.execute();
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @Override
    public List<Recipe> findTopViewed(int limit) {
        List<Recipe> lstRecipe = new ArrayList<>();
        if (con == null) {
            return lstRecipe;
        }
        // Chi mon da duyet, xep theo luot xem giam dan; trung luot xem
        // thi mon co id nho hon (dang truoc) len truoc cho thu tu on dinh.
        String sql = "select * from recipes where status=true order by luot_xem desc, id asc limit ?";
        try {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, limit);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                lstRecipe.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(RecipeImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lstRecipe;
    }
}
