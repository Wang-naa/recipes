/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package data.dao;

import java.util.List;
import model.Recipe;

/**
 * DAO cho cong thuc nau an. Anh xa tu ProductDao cua project shopping mau:
 * findAll() / insert(...) tuong duong, them find(id), findByCategory(id_category)
 * va search(keyword) phuc vu trang chi tiet va tim kiem.
 */
public interface RecipeDao {
    public List<Recipe> findAll();
    public Recipe find(int id);
    public List<Recipe> findByCategory(int id_category);
    public List<Recipe> search(String keyword);
    // id_user: id nguoi dang (0 neu khong biet, luu thanh NULL). De
    // AddRecipeServlet truyen user.getId() vao day.
    public void insert(int id_category, int id_user, String image, String name, int time, int servings, String difficulty, String description, String ingredients, String steps, boolean status);
    // Xoa 1 mon, CHI khi dung la mon cua chinh id_user do dang (dieu kien
    // id_user=? trong SQL, mon mau co id_user NULL nen khong ai xoa duoc).
    public void delete(int id, int id_user);
}
