/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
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
 * Quen mat khau (/forgot-password). Project chua co SMTP nen khong gui
 * email: xac minh bang email + so dien thoai da dang ky, roi doi mat
 * khau moi. doGet forward /views/forgot-password.jsp; doPost kiem tra,
 * sai thi session "error_forgot" + redirect forgot-password; dung thi
 * updatePassword roi redirect login kem session "msg_login".
 */
@WebServlet(name = "ForgotPasswordServlet", urlPatterns = {"/forgot-password"})
public class ForgotPasswordServlet extends HttpServlet {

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
        request.setAttribute("title", "Quên mật khẩu - Công thức nấu ăn");
        request.getRequestDispatcher("/views/forgot-password.jsp").forward(request, response);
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
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String repassword = request.getParameter("repassword");
        String err = null;
        User user = null;
        if (email == null || email.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || repassword == null || repassword.trim().isEmpty()) {
            err = "Vui lòng nhập đầy đủ email, số điện thoại và mật khẩu mới!";
        } else if (!email.trim().contains("@")) {
            err = "Email không hợp lệ!";
        } else if (!password.equals(repassword)) {
            err = "Mật khẩu nhập lại không khớp!";
        } else if (password.length() < 6) {
            err = "Mật khẩu phải có ít nhất 6 ký tự!";
        } else {
            user = Database.getUserDao().findByEmail(email.trim());
            if (user == null) {
                err = "Email này chưa được đăng ký!";
            } else {
                String uphone = user.getPhone() == null ? "" : user.getPhone();
                if (!uphone.equals(phone.trim())) {
                    err = "Số điện thoại không khớp với tài khoản này!";
                }
            }
        }
        if (err != null) {
            request.getSession().setAttribute("error_forgot", err);
            response.sendRedirect("forgot-password");
            return;
        }
        boolean ok = Database.getUserDao().updatePassword(user.getId(), password);
        if (!ok) {
            request.getSession().setAttribute("error_forgot", "Đổi mật khẩu thất bại, mời bạn thử lại!");
            response.sendRedirect("forgot-password");
            return;
        }
        request.getSession().removeAttribute("error_forgot");
        request.getSession().setAttribute("msg_login", "Đổi mật khẩu thành công, mời bạn đăng nhập lại!");
        response.sendRedirect("login");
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
