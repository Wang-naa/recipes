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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Category;
import model.Recipe;
import model.User;

/**
 * Trang chi tiet cong thuc (/recipe?id=...). Servlet moi so voi project
 * shopping mau, theo dung cau truc cac servlet con lai.
 * - Tim thay: setAttribute "recipe" + "lstCategory" (+ "lstRelated") roi forward /views/recipe.jsp.
 * - Khong tim thay (sai id / khong co id): redirect ve trang chu.
 * - Mon cho duyet (status=false): chi chu mon + admin duoc xem, nguoi
 *   khac (ke ca khach) ve trang chu.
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
        // Mon cho duyet (status=false): chi chu mon + admin duoc xem, nguoi
        // khac (ke ca khach) ve trang chu. Mon da duyet thi ai cung xem duoc.
        if (!recipe.isStatus()) {
            HttpSession session = request.getSession(false);
            User user = (session == null) ? null : (User) session.getAttribute("user");
            boolean allowed = user != null
                    && (user.getId() == recipe.getId_user() || "admin".equals(user.getRole()));
            if (!allowed) {
                response.sendRedirect("home");
                return;
            }
        }
        // Dem luot xem: tang 1 khi co nguoi mo trang chi tiet (chi dem sau
        // khi qua duoc cua kiem tra mon cho duyet o tren). Moi phien
        // (session) chi tinh 1 lan cho 1 mon: F5 lai trang khong lam so
        // tang ao; dong trinh duyet mo phien moi thi dem lai tu dau.
        HttpSession viewSession = request.getSession(true);
        Set<Integer> viewed = (Set<Integer>) viewSession.getAttribute("viewedRecipes");
        if (viewed == null) {
            viewed = new HashSet<>();
            viewSession.setAttribute("viewedRecipes", viewed);
        }
        if (viewed.add(recipe.getId())) {
            Database.getRecipeDao().tangLuotXem(recipe.getId());
            // Nap lai mon de so luot xem hien tren trang la so moi nhat.
            recipe = Database.getRecipeDao().find(recipe.getId());
        }
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        request.setAttribute("lstCategory", lstCategory);
        request.setAttribute("recipe", recipe);
        // Cac mon cung danh muc (de hien thi "Mon lien quan"), loai mon hien tai ra.
        // Chi lay mon da duyet de khong lo link mon cho duyet ra ngoai.
        List<Recipe> lstRelated = Database.getRecipeDao().findByCategory(recipe.getId_category());
        int currentId = recipe.getId();
        lstRelated.removeIf(r -> r.getId() == currentId || !r.isStatus());
        request.setAttribute("lstRelated", lstRelated);
        // Cam xuc kieu Cookpad (😋/❤️/👏) cua mon nay: so luot tung loai +
        // cam xuc cua chinh nguoi dang xem (de to dam nut da chon).
        Map<String, Integer> camXucCounts = Database.getCamXucDao().getCounts(recipe.getId());
        request.setAttribute("camXucCounts", camXucCounts);
        // Cam xuc cua chinh nguoi dang xem (de to dam nut da chon).
        HttpSession sess = request.getSession(false);
        User cur = (sess == null) ? null : (User) sess.getAttribute("user");
        if (cur != null) {
            request.setAttribute("myCamXuc", Database.getCamXucDao().findLoai(recipe.getId(), cur.getId()));
        }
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
