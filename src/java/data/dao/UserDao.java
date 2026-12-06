/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package data.dao;

import java.util.List;
import model.User;

/**
 * DAO cho nguoi dung (giu nguyen nhu project shopping mau).
 */
public interface UserDao {
    public User findUser(String emailphone, String password);
    public User findByEmail(String email);
    public boolean insert(User user);
    public boolean updatePassword(int id, String newPassword);
    // Tat ca tai khoan (trang Quan tri hien danh sach nguoi dung).
    public List<User> findAll();
}
