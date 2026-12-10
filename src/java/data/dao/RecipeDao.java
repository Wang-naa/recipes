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
    // Xoa 1 mon bat ky theo id (CHI dung cho Admin: admin xoa duoc ca
    // mon mau co id_user NULL; chu mon dung delete(id, id_user) de co
    // kiem tra quyen trong SQL).
    public void deleteAny(int id);
    // Cap nhat 1 mon (dung cho Sua mon): cung chi chu mon moi duoc sua,
    // dieu kien "id=? and id_user=?" trong SQL nhu delete.
    public void update(Recipe recipe);
    // Duyet / tu choi mon (CHI Admin dung): doi status cua 1 mon bat ky.
    // status=true: mon hien tren web; status=false: mon cho duyet (chi
    // chu mon + admin thay duoc).
    public void updateStatus(int id, boolean status);
    // Tat ca mon cua 1 nguoi dang (trang "Mon cua toi").
    public List<Recipe> findByUser(int id_user);
    // Tang luot xem cua 1 mon len 1 (goi khi co nguoi mo trang chi tiet).
    public void tangLuotXem(int id);
    // Top mon duoc xem nhieu nhat (chi mon da duyet), de hien muc
    // "Mon xem nhieu nhat" o trang chu.
    public List<Recipe> findTopViewed(int limit);
}
