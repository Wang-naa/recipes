/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import data.utils.API;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.Category;
import model.User;

/**
 * Dang nhap (/login). Giu nguyen luong cua LoginServlet trong
 * project shopping mau: doGet forward /views/login.jsp; doPost doc
 * emailphone + password, goi Database.getUserDao().findUser(...);
 * sai thi session "error_login" + redirect login; dung thi session
 * "user" + "username" roi redirect home.
 * Da sua so voi ban mau: tai khoan admin truoc day bi redirect sang "admin"
 * (khong co servlet/trang nao ten do -> loi 404) va khong duoc set session.
 * Nay admin cung duoc set session nhu nguoi dung thuong va ve trang chu.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet LoginServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet LoginServlet at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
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
        // Navbar can lstCategory de hien dropdown Danh muc (neu khong set,
        // trang login se co dropdown rong).
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        request.setAttribute("lstCategory", lstCategory);
        request.setAttribute("title", "Đăng nhập - Công thức nấu ăn");
        request.getRequestDispatcher("/views/login.jsp").forward(request, response);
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
        String emailphone = request.getParameter("emailphone");
        String password = request.getParameter("password");
        if (emailphone == null || emailphone.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            request.getSession().setAttribute("error_login", "Vui lòng nhập email/số điện thoại và mật khẩu!");
            response.sendRedirect("login");
            return;
        }
        User user = Database.getUserDao().findUser(emailphone.trim(), password.trim());
        if (user == null) {
            request.getSession().setAttribute("error_login", "Thông tin đăng nhập không đúng!");
            response.sendRedirect("login");
        } else {
            // Ca admin va user thuong deu duoc set session va ve trang chu.
            // (Ban mau redirect admin sang "admin" — khong co trang do nen loi 404.)
            request.getSession().removeAttribute("error_login");
            request.getSession().setAttribute("user", user);
            request.getSession().setAttribute("username", API.getName(user.getName()));
            response.sendRedirect("home");
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
