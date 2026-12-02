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
import jakarta.servlet.http.HttpSession;
import model.Recipe;
import model.User;

/**
 * Xoa cong thuc (/delete-recipe, chi qua POST tu form o trang chi tiet).
 * Chi nguoi dang mon do moi duoc xoa: kiem tra 2 lop - servlet so
 * recipe.getId_user() voi user.getId(), DAO xoa bang dieu kien
 * "id=? and id_user=?" nen ke ca go truc tiep URL cung khong xoa duoc
 * mon cua nguoi khac (mon mau co id_user NULL thi khong ai xoa duoc).
 */
@WebServlet(name = "DeleteRecipeServlet", urlPatterns = {"/delete-recipe"})
public class DeleteRecipeServlet extends HttpServlet {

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
        // Chua dang nhap thi ve trang login (giong AddRecipeServlet).
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        User user = (User) session.getAttribute("user");
        int id = parseInt(request.getParameter("id"), -1);
        if (id <= 0) {
            response.sendRedirect("home");
            return;
        }
        Recipe recipe = Database.getRecipeDao().find(id);
        if (recipe == null) {
            response.sendRedirect("home");
            return;
        }
        // Khong phai mon minh dang thi khong duoc xoa: quay lai trang chi tiet.
        if (recipe.getId_user() != user.getId()) {
            response.sendRedirect("recipe?id=" + id);
            return;
        }
        Database.getRecipeDao().delete(id, user.getId());
        response.sendRedirect("home");
    }

    /**
     * Handles the HTTP <code>GET</code> method.
     * Khong xoa qua GET (tranh bam nham link / bot quet link): ve trang chu.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("home");
    }

    private int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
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
    }

}
