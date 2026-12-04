/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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
        // Tham so loc: fav (yeu thich), keyword (tim kiem), id_category (1 danh muc).
        String fav = request.getParameter("fav");
        String keyword = request.getParameter("keyword");
        String id_category = request.getParameter("id_category");
        // Phan trang: 12 mon/trang. Chi ap dung cho che do loc (1 danh muc, tim kiem,
        // yeu thich). Trang chu hien tat ca danh muc thi gioi han 8 mon/danh muc o
        // body.jsp nen khong cat danh sach o day.
        int pageSize = 12;
        int page = 1;
        try {
            String p = request.getParameter("page");
            if (p != null) {
                page = Integer.parseInt(p.trim());
            }
        } catch (NumberFormatException e) {
            page = 1;
        }
        if (page < 1) {
            page = 1;
        }
        // Mon yeu thich: tham so "fav" la danh sach id cach nhau boi dau phay
        // (footer.jsp doc tu localStorage roi chuyen sang day). Chi lay cac mon
        // co id hop le, hien trong che do favOnly (body.jsp co nhanh rieng).
        List<Recipe> lstRecipe;
        boolean paginate = true;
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
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            // Tim kiem: loc theo ten/mo ta/nguyen lieu.
            lstRecipe = Database.getRecipeDao().search(keyword.trim());
            request.setAttribute("keyword", keyword.trim());
        } else if (id_category != null && !id_category.trim().isEmpty()) {
            // 1 danh muc: chi lay mon cua danh muc do (de phan trang dung).
            int catId = 0;
            try {
                catId = Integer.parseInt(id_category.trim());
            } catch (NumberFormatException e) {
                catId = 0;
            }
            lstRecipe = (catId > 0) ? Database.getRecipeDao().findByCategory(catId) : Database.getRecipeDao().findAll();
        } else {
            // Trang chu: lay tat ca, khong phan trang o day.
            lstRecipe = Database.getRecipeDao().findAll();
            paginate = false;
        }
        // Cat trang hien tai (chi khi phan trang).
        int totalRecipes = lstRecipe.size();
        int totalPages = (int) Math.ceil((double) totalRecipes / pageSize);
        if (totalPages == 0) {
            totalPages = 1;
        }
        if (page > totalPages) {
            page = totalPages;
        }
        if (paginate) {
            int from = (page - 1) * pageSize;
            int to = Math.min(from + pageSize, totalRecipes);
            lstRecipe = lstRecipe.subList(from, to);
        }
        request.setAttribute("lstRecipe", lstRecipe);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecipes", totalRecipes);
        request.setAttribute("id_category", id_category);
        // Chuoi tham so de giu bo loc khi chuyen trang (vd "id_category=1&").
        // URLEncoder de ky tu dac biet (dau cach, dau phay) khong lam hong link.
        StringBuilder pageQuery = new StringBuilder();
        if (id_category != null && !id_category.trim().isEmpty()) {
            pageQuery.append("id_category=").append(URLEncoder.encode(id_category.trim(), StandardCharsets.UTF_8)).append("&");
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            pageQuery.append("keyword=").append(URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8)).append("&");
        }
        if (fav != null && !fav.trim().isEmpty()) {
            pageQuery.append("fav=").append(URLEncoder.encode(fav.trim(), StandardCharsets.UTF_8)).append("&");
        }
        request.setAttribute("pageQuery", pageQuery.toString());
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
