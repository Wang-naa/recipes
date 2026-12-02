/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import model.Category;
import model.User;

/**
 * Them cong thuc moi (/add-recipe). Chi nguoi da dang nhap moi duoc them:
 * doGet/doPost deu kiem tra session "user", chua dang nhap thi redirect ve /login.
 * Form gui len: name, id_category, time, difficulty, servings, image,
 * description, ingredients, steps. Luu qua RecipeDao.insert(...) roi ve trang chu.
 * ingredients/steps: nguoi dung go moi muc mot dong, servlet doi xuong dong
 * thanh ";" cho khop cach luu trong DB (trang chi tiet tach bang ";").
 */
@WebServlet(name = "AddRecipeServlet", urlPatterns = {"/add-recipe"})
public class AddRecipeServlet extends HttpServlet {

    // Anh mac dinh khi nguoi dung khong dan link anh (Unsplash, da kiem tra HTTP 200).
    private static final String DEFAULT_IMAGE = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800";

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
            out.println("<title>Servlet AddRecipeServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet AddRecipeServlet at " + request.getContextPath() + "</h1>");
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
        // Chua dang nhap thi ve trang login (giong LoginServlet).
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        // Navbar can lstCategory; form can lstCategory de chon danh muc.
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        request.setAttribute("lstCategory", lstCategory);
        request.setAttribute("title", "Thêm công thức - Bếp Việt");
        request.getRequestDispatcher("/views/add-recipe.jsp").forward(request, response);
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
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        String name = trim(request.getParameter("name"));
        if (name.isEmpty()) {
            List<Category> lstCategory = Database.getCategoryDao().findAll();
            request.setAttribute("lstCategory", lstCategory);
            request.setAttribute("title", "Thêm công thức - Bếp Việt");
            request.setAttribute("error_add", "Vui lòng nhập tên món ăn!");
            request.getRequestDispatcher("/views/add-recipe.jsp").forward(request, response);
            return;
        }
        int idCategory = parseInt(request.getParameter("id_category"), 1);
        int time = parseInt(request.getParameter("time"), 30);
        int servings = parseInt(request.getParameter("servings"), 2);
        String difficulty = trim(request.getParameter("difficulty"));
        if (difficulty.isEmpty()) {
            difficulty = "Dễ";
        }
        String image = trim(request.getParameter("image"));
        if (image.isEmpty()) {
            image = DEFAULT_IMAGE;
        }
        String description = trim(request.getParameter("description"));
        String ingredients = toSemicolon(request.getParameter("ingredients"));
        String steps = toSemicolon(request.getParameter("steps"));
        // Luu kem id nguoi dang de sau nay chi chinh nguoi do moi duoc xoa mon nay.
        User user = (User) session.getAttribute("user");
        Database.getRecipeDao().insert(idCategory, user.getId(), image, name, time, servings, difficulty, description, ingredients, steps, true);
        response.sendRedirect("home");
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    // Doi xuong dong thanh ";" de khop cach luu trong DB (trang chi tiet tach bang ";").
    private String toSemicolon(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\r\n", ";").replace("\n", ";").trim();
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
