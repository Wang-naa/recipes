/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import data.utils.API;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.Category;
import model.User;

/**
 * Dang ky tai khoan moi (/register).
 * doGet forward /views/register.jsp; doPost kiem tra du lieu, neu email
 * da ton tai hoac mat khau khong khop thi session "error_register" +
 * redirect register; dung thi insert user moi (role "user") roi tu dong
 * dang nhap (set session "user" + "username") va redirect home.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        request.setAttribute("lstCategory", lstCategory);
        request.setAttribute("title", "Đăng ký - Công thức nấu ăn");
        request.getRequestDispatcher("/views/register.jsp").forward(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String repassword = request.getParameter("repassword");
        String err = null;
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || repassword == null || repassword.trim().isEmpty()) {
            err = "Vui lòng nhập đầy đủ họ tên, email và mật khẩu!";
        } else if (!email.trim().contains("@")) {
            err = "Email không hợp lệ!";
        } else if (!password.equals(repassword)) {
            err = "Mật khẩu nhập lại không khớp!";
        } else if (password.length() < 6) {
            err = "Mật khẩu phải có ít nhất 6 ký tự!";
        } else if (Database.getUserDao().findByEmail(email.trim()) != null) {
            err = "Email này đã được đăng ký, mời bạn đăng nhập!";
        }
        if (err != null) {
            request.getSession().setAttribute("error_register", err);
            response.sendRedirect("register");
            return;
        }
        User nu = new User(0, name.trim(), email.trim(),
                phone == null ? "" : phone.trim(), password, "user");
        boolean ok = Database.getUserDao().insert(nu);
        if (!ok) {
            request.getSession().setAttribute("error_register", "Đăng ký thất bại, mời bạn thử lại!");
            response.sendRedirect("register");
            return;
        }
        // Dang ky xong: tu dong dang nhap roi ve trang chu.
        User user = Database.getUserDao().findUser(email.trim(), password);
        if (user == null) {
            request.getSession().setAttribute("msg_login", "Đăng ký thành công, mời bạn đăng nhập!");
            response.sendRedirect("login");
            return;
        }
        request.getSession().removeAttribute("error_register");
        request.getSession().setAttribute("user", user);
        request.getSession().setAttribute("username", API.getName(user.getName()));
        response.sendRedirect("home");
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
