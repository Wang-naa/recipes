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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Category;
import model.Recipe;
import model.User;

/**
 * Trang Quan tri (/admin). Chi tai khoan co role "admin" moi vao duoc
 * (kiem tra o doGet/doPost, khong phai admin thi ve trang chu). Day la
 * noi cot "role" trong bang users duoc dung den — truoc day khong co
 * servlet nao kiem tra role.
 * - Xem toan bo mon an, xoa bat ky mon nao (ke ca mon cua nguoi khac).
 * - Quan ly danh muc: them / doi ten / xoa (dung CategoryDao.insert,
 *   update, delete — truoc day khong co giao dien nao goi cac ham nay).
 * - Xem danh sach tai khoan.
 */
@WebServlet(name = "AdminServlet", urlPatterns = {"/admin"})
public class AdminServlet extends HttpServlet {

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
            out.println("<title>Servlet AdminServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet AdminServlet at " + request.getContextPath() + "</h1>");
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
        if (!isAdmin(request)) {
            response.sendRedirect("home");
            return;
        }
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        List<Recipe> lstRecipe = Database.getRecipeDao().findAll();
        List<User> lstUser = Database.getUserDao().findAll();
        // Bang tra nhanh de JSP hien ten danh muc / ten nguoi dang thay vi id.
        Map<Integer, String> catNames = new HashMap<>();
        for (Category c : lstCategory) {
            catNames.put(c.getId(), c.getName());
        }
        Map<Integer, String> userNames = new HashMap<>();
        for (User u : lstUser) {
            userNames.put(u.getId(), u.getName());
        }
        // So mon trong tung danh muc (de chan xoa danh muc con mon).
        Map<Integer, Integer> catCounts = new HashMap<>();
        int userPosted = 0;
        int pendingCount = 0;
        for (Recipe r : lstRecipe) {
            catCounts.put(r.getId_category(), catCounts.getOrDefault(r.getId_category(), 0) + 1);
            if (r.getId_user() != 0) {
                userPosted++;
            }
            if (!r.isStatus()) {
                pendingCount++;
            }
        }
        request.setAttribute("lstCategory", lstCategory);
        request.setAttribute("lstRecipe", lstRecipe);
        request.setAttribute("lstUser", lstUser);
        request.setAttribute("catNames", catNames);
        request.setAttribute("userNames", userNames);
        request.setAttribute("catCounts", catCounts);
        request.setAttribute("totalRecipes", lstRecipe.size());
        request.setAttribute("totalUsers", lstUser.size());
        request.setAttribute("totalCategories", lstCategory.size());
        request.setAttribute("userPosted", userPosted);
        request.setAttribute("pendingCount", pendingCount);
        request.setAttribute("title", "Quản trị - Bếp Việt");
        request.getRequestDispatcher("/views/admin.jsp").forward(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     * Cac thao tac qua tham so "action": deleteRecipe, approveRecipe,
     * rejectRecipe, addCategory, renameCategory, deleteCategory. Xong thi
     * redirect ve /admin (mau PRG: tranh F5 gui lai form).
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendRedirect("home");
            return;
        }
        HttpSession session = request.getSession();
        String action = trim(request.getParameter("action"));
        if ("deleteRecipe".equals(action)) {
            int id = parseInt(request.getParameter("id"), -1);
            Recipe recipe = (id > 0) ? Database.getRecipeDao().find(id) : null;
            if (recipe != null) {
                // Admin xoa duoc mon cua bat ky ai, ke ca mon mau
                // (id_user NULL): dung deleteAny, KHONG dung
                // delete(id, id_user) vi NULL khong bao gio khop
                // dieu kien id_user=? trong SQL.
                Database.getRecipeDao().deleteAny(id);
                session.setAttribute("msg_admin", "Đã xóa món \"" + recipe.getName() + "\".");
            }
        } else if ("approveRecipe".equals(action)) {
            int id = parseInt(request.getParameter("id"), -1);
            Recipe recipe = (id > 0) ? Database.getRecipeDao().find(id) : null;
            if (recipe != null) {
                // Duyet: doi status=false -> true, mon hien tren web ngay.
                Database.getRecipeDao().updateStatus(id, true);
                session.setAttribute("msg_admin", "Đã duyệt món \"" + recipe.getName() + "\" — món đã hiện trên web.");
            }
        } else if ("rejectRecipe".equals(action)) {
            int id = parseInt(request.getParameter("id"), -1);
            Recipe recipe = (id > 0) ? Database.getRecipeDao().find(id) : null;
            if (recipe != null) {
                // Tu choi = xoa mon (dung deleteAny nhu nut Xoa); nguoi
                // dang co the dang lai neu muon.
                Database.getRecipeDao().deleteAny(id);
                session.setAttribute("msg_admin", "Đã từ chối (xóa) món \"" + recipe.getName() + "\".");
            }
        } else if ("addCategory".equals(action)) {
            String name = trim(request.getParameter("name"));
            if (name.isEmpty()) {
                session.setAttribute("error_admin", "Vui lòng nhập tên danh mục!");
            } else {
                Database.getCategoryDao().insert(name);
                session.setAttribute("msg_admin", "Đã thêm danh mục \"" + name + "\".");
            }
        } else if ("renameCategory".equals(action)) {
            int id = parseInt(request.getParameter("id"), -1);
            String newName = trim(request.getParameter("newName"));
            if (id <= 0 || newName.isEmpty()) {
                session.setAttribute("error_admin", "Tên danh mục mới không được để trống!");
            } else {
                Database.getCategoryDao().update(id, newName);
                session.setAttribute("msg_admin", "Đã đổi tên danh mục thành \"" + newName + "\".");
            }
        } else if ("deleteCategory".equals(action)) {
            int id = parseInt(request.getParameter("id"), -1);
            Category category = (id > 0) ? Database.getCategoryDao().find(id) : null;
            if (category != null) {
                // Khong xoa danh muc con mon (khoa ngoai se chan, bao loi
                // truoc de nguoi dung hieu ly do).
                int count = Database.getRecipeDao().findByCategory(id).size();
                if (count > 0) {
                    session.setAttribute("error_admin", "Danh mục \"" + category.getName()
                            + "\" còn " + count + " món, không xóa được. Hãy chuyển hoặc xóa các món đó trước.");
                } else {
                    Database.getCategoryDao().delete(id);
                    session.setAttribute("msg_admin", "Đã xóa danh mục \"" + category.getName() + "\".");
                }
            }
        }
        response.sendRedirect("admin");
    }

    // Chi admin moi duoc vao: da dang nhap VA role == "admin".
    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        User user = (User) session.getAttribute("user");
        return user != null && "admin".equals(user.getRole());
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
