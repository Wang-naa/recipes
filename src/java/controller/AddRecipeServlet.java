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
import model.User;

/**
 * Them cong thuc moi (/add-recipe). Chi nguoi da dang nhap moi duoc them:
 * doGet/doPost deu kiem tra session "user", chua dang nhap thi redirect ve /login.
 * Form gui len: name, id_category, time, difficulty, servings, imageFile
 * (file anh upload, khong con o dan link), description, ingredients, steps.
 * Anh upload duoc ImageUtil doi sang WebP roi luu vao web/assets/images/
 * (ten file luu vao DB); khong upload thi dung anh mac dinh mac-dinh.webp.
 * ingredients/steps: nguoi dung go moi muc mot dong, servlet doi xuong dong
 * thanh ";" cho khop cach luu trong DB (trang chi tiet tach bang ";").
 * Can @MultipartConfig de doc duoc file upload qua request.getPart().
 */
@WebServlet(name = "AddRecipeServlet", urlPatterns = {"/add-recipe"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class AddRecipeServlet extends HttpServlet {

    // Anh mac dinh khi nguoi dung khong upload anh (file local mac-dinh.webp).
    private static final String DEFAULT_IMAGE = ImageUtil.DEFAULT_IMAGE;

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
        // Anh: upload file, server doi sang WebP (ImageUtil); khong co file
        // thi dung anh mac dinh. File loi (khong phai anh) thi bao loi,
        // hien lai form nhu khi thieu ten mon.
        String image = DEFAULT_IMAGE;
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
                List<Category> lstCategory = Database.getCategoryDao().findAll();
                request.setAttribute("lstCategory", lstCategory);
                request.setAttribute("title", "Thêm công thức - Bếp Việt");
                request.setAttribute("error_add", "File ảnh không đọc được, vui lòng chọn file ảnh JPG/PNG/GIF!");
                request.getRequestDispatcher("/views/add-recipe.jsp").forward(request, response);
                return;
            }
            image = saved;
        }
        String description = trim(request.getParameter("description"));
        String ingredients = toSemicolon(request.getParameter("ingredients"));
        String steps = toSemicolon(request.getParameter("steps"));
        // Luu kem id nguoi dang de sau nay chi chinh nguoi do moi duoc xoa mon nay.
        // Mon moi can admin duyet moi hien tren web (status=false): admin
        // tu dang thi duyet ngay (status=true). Mon mau + mon da co san
        // deu co status=true nen khong anh huong.
        User user = (User) session.getAttribute("user");
        boolean approved = "admin".equals(user.getRole());
        Database.getRecipeDao().insert(idCategory, user.getId(), image, name, time, servings, difficulty, description, ingredients, steps, approved);
        if (approved) {
            response.sendRedirect("home");
        } else {
            // Ve "Mon cua toi" de thay mon vua dang kem nhan "Cho duyet".
            response.sendRedirect("my-recipes");
        }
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
