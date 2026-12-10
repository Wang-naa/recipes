/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import data.utils.ImageUtil;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.util.List;
import model.Category;
import model.Recipe;
import model.User;

/**
 * Sua cong thuc (/edit-recipe). Chi nguoi da dang mon do moi duoc sua:
 * kiem tra 2 lop nhu DeleteRecipeServlet — servlet so recipe.getId_user()
 * voi user.getId(), DAO sua bang dieu kien "id=? and id_user=?".
 * Form giong add-recipe.jsp nhung dien san gia tri cu; ingredients/steps
 * doi ";" thanh xuong dong de hien trong textarea, khi luu doi nguoc lai.
 * Anh: upload file moi thi ImageUtil doi sang WebP va xoa file anh local
 * cu (neu co); khong upload thi giu anh cu.
 * Can @MultipartConfig de doc duoc file upload qua request.getPart().
 */
@WebServlet(name = "EditRecipeServlet", urlPatterns = {"/edit-recipe"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class EditRecipeServlet extends HttpServlet {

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
            out.println("<title>Servlet EditRecipeServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet EditRecipeServlet at " + request.getContextPath() + "</h1>");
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
        // Chua dang nhap thi ve trang login (giong AddRecipeServlet).
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        User user = (User) session.getAttribute("user");
        Recipe recipe = findRecipe(request, user);
        if (recipe == null) {
            response.sendRedirect("home");
            return;
        }
        // Mon khong phai cua minh: quay lai trang chi tiet mon do.
        if (recipe.getId_user() != user.getId()) {
            response.sendRedirect("recipe?id=" + recipe.getId());
            return;
        }
        showForm(request, response, recipe, null);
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
        User user = (User) session.getAttribute("user");
        Recipe recipe = findRecipe(request, user);
        if (recipe == null) {
            response.sendRedirect("home");
            return;
        }
        if (recipe.getId_user() != user.getId()) {
            response.sendRedirect("recipe?id=" + recipe.getId());
            return;
        }
        String name = trim(request.getParameter("name"));
        if (name.isEmpty()) {
            showForm(request, response, recipe, "Vui lòng nhập tên món ăn!");
            return;
        }
        int idCategory = parseInt(request.getParameter("id_category"), recipe.getId_category());
        int time = parseInt(request.getParameter("time"), recipe.getTime());
        int servings = parseInt(request.getParameter("servings"), recipe.getServings());
        String difficulty = trim(request.getParameter("difficulty"));
        if (difficulty.isEmpty()) {
            difficulty = recipe.getDifficulty();
        }
        // Anh: co upload file moi thi doi sang WebP, xoa file anh local cu;
        // khong upload thi giu anh cu (khac voi them moi la dung anh mac dinh).
        // File loi (khong phai anh) thi bao loi, hien lai form.
        String image = recipe.getImage();
        Part imagePart = null;
        try {
            imagePart = request.getPart("imageFile");
        } catch (Exception e) {
            imagePart = null;
        }
        if (imagePart != null && imagePart.getSize() > 0) {
            String uploadDir = getServletContext().getRealPath("/assets/images");
            String saved = null;
            try {
                saved = ImageUtil.saveAsWebp(imagePart, name, uploadDir);
            } catch (Exception e) {
                saved = null;
            }
            if (saved == null) {
                showForm(request, response, recipe, "File ảnh không đọc được, vui lòng chọn file ảnh JPG/PNG/GIF!");
                return;
            }
            ImageUtil.deleteLocalImage(recipe.getImage(), uploadDir);
            image = saved;
        }
        String description = trim(request.getParameter("description"));
        String ingredients = toSemicolon(request.getParameter("ingredients"));
        String steps = toSemicolon(request.getParameter("steps"));
        Recipe updated = new Recipe(recipe.getId(), idCategory, user.getId(), image,
                name, time, servings, difficulty, description, ingredients, steps, recipe.isStatus(), recipe.getLuot_xem());
        Database.getRecipeDao().update(updated);
        response.sendRedirect("recipe?id=" + recipe.getId());
    }

    // Tim mon theo tham so "id"; tra null neu khong co id / khong tim thay.
    private Recipe findRecipe(HttpServletRequest request, User user) {
        int id = parseInt(request.getParameter("id"), -1);
        if (id <= 0) {
            return null;
        }
        return Database.getRecipeDao().find(id);
    }

    // Hien form sua: nap san gia tri cu; ingredients/steps doi ";" thanh
    // xuong dong de hien trong textarea (khi luu doi nguoc lai thanh ";").
    private void showForm(HttpServletRequest request, HttpServletResponse response, Recipe recipe, String error)
            throws ServletException, IOException {
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        request.setAttribute("lstCategory", lstCategory);
        request.setAttribute("recipe", recipe);
        request.setAttribute("ingredientsText", recipe.getIngredients() == null ? "" : recipe.getIngredients().replace(";", "\n"));
        request.setAttribute("stepsText", recipe.getSteps() == null ? "" : recipe.getSteps().replace(";", "\n"));
        request.setAttribute("title", "Sửa công thức - " + recipe.getName());
        if (error != null) {
            request.setAttribute("error_edit", error);
        }
        request.getRequestDispatcher("/views/edit-recipe.jsp").forward(request, response);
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

    // Doi xuong dong thanh ";" de khop cach luu trong DB (giong AddRecipeServlet).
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
