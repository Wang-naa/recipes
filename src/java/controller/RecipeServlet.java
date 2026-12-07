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
import java.util.List;
import model.Category;
import model.Recipe;

/**
 * Trang chi tiet cong thuc (/recipe?id=...). Servlet moi so voi project
 * shopping mau, theo dung cau truc cac servlet con lai.
 * - Tim thay: setAttribute "recipe" + "lstCategory" (+ "lstRelated") roi forward /views/recipe.jsp.
 * - Khong tim thay (sai id / khong co id): redirect ve trang chu.
 */
@WebServlet(name = "RecipeServlet", urlPatterns = {"/recipe"})
public class RecipeServlet extends HttpServlet {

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
            out.println("<title>Servlet RecipeServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet RecipeServlet at " + request.getContextPath() + "</h1>");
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
        String idParam = request.getParameter("id");
        Recipe recipe = null;
        if (idParam != null) {
            try {
                recipe = Database.getRecipeDao().find(Integer.parseInt(idParam));
            } catch (NumberFormatException ex) {
                recipe = null;
            }
        }
        if (recipe == null) {
            // Khong tim thay cong thuc: quay ve trang chu.
            response.sendRedirect("home");
            return;
        }
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        request.setAttribute("lstCategory", lstCategory);
        request.setAttribute("recipe", recipe);
        // Cac mon cung danh muc (de hien thi "Mon lien quan"), loai mon hien tai ra.
        List<Recipe> lstRelated = Database.getRecipeDao().findByCategory(recipe.getId_category());
        int currentId = recipe.getId();
        lstRelated.removeIf(r -> r.getId() == currentId);
        request.setAttribute("lstRelated", lstRelated);
        request.setAttribute("title", recipe.getName() + " - Công thức nấu ăn");
        request.getRequestDispatcher("/views/recipe.jsp").forward(request, response);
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
        processRequest(request, response);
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
