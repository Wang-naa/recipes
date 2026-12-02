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
import java.util.ArrayList;
import java.util.List;
import model.Category;
import model.Recipe;

/**
 * Trang chu (/home). Giu nguyen luong cua HomeServlet trong project shopping mau,
 * chi doi Product -> Recipe (lstProduct -> lstRecipe). Them tim kiem theo
 * tham so "keyword" (form Search o navbar gui len).
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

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
            out.println("<title>Servlet HomeServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet HomeServlet at " + request.getContextPath() + "</h1>");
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
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        request.setAttribute("lstCategory", lstCategory);
        // Mon yeu thich: tham so "fav" la danh sach id cach nhau boi dau phay
        // (footer.jsp doc tu localStorage roi chuyen sang day). Chi lay cac mon
        // co id hop le, hien trong che do favOnly (body.jsp co nhanh rieng).
        String fav = request.getParameter("fav");
        List<Recipe> lstRecipe;
        if (fav != null && !fav.trim().isEmpty()) {
            lstRecipe = new ArrayList<>();
            for (String part : fav.split(",")) {
                try {
                    Recipe r = Database.getRecipeDao().find(Integer.parseInt(part.trim()));
                    if (r != null) {
                        lstRecipe.add(r);
                    }
                } catch (NumberFormatException e) {
                    // Bo qua id khong hop le.
                }
            }
            request.setAttribute("favOnly", true);
            request.setAttribute("title", "Món yêu thích - Bếp Việt");
        } else {
            // Tim kiem: neu co keyword thi loc theo ten/mo ta/nguyen lieu, neu khong thi lay tat ca.
            String keyword = request.getParameter("keyword");
            if (keyword != null && !keyword.trim().isEmpty()) {
                lstRecipe = Database.getRecipeDao().search(keyword.trim());
                request.setAttribute("keyword", keyword.trim());
            } else {
                lstRecipe = Database.getRecipeDao().findAll();
            }
        }
        request.setAttribute("lstRecipe", lstRecipe);
        String id_category = request.getParameter("id_category");
        request.setAttribute("id_category", id_category);
        request.setAttribute("title", "Trang chủ - Công thức nấu ăn");
        request.getRequestDispatcher("/views/home.jsp").forward(request, response);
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
