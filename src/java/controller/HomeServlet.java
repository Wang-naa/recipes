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
import java.text.Collator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import model.Category;
import model.Recipe;

/**
 * Trang chu (/home). Giu nguyen luong cua HomeServlet trong project shopping mau,
 * chi doi Product -> Recipe (lstProduct -> lstRecipe). Them tim kiem theo
 * tham so "keyword" (form Search o navbar gui len), sap xep + loc theo
 * tham so "sort" / "maxTime" / "difficulty" (thanh cong cu o body.jsp):
 * loc + sap xep lam o controller truoc khi phan trang, DAO giu nguyen.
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
        // Tham so sap xep + loc them (thanh cong cu o body.jsp):
        // sort = mac-dinh | ten-az | ten-za | nhanh-nhat | lau-nhat | de-nhat | kho-nhat
        // maxTime = thoi gian toi da (phut), 0 = khong gioi han
        // difficulty = De | Trung binh | Kho, rong = tat ca.
        String sort = request.getParameter("sort");
        if (sort == null || (!sort.equals("mac-dinh") && !sort.equals("ten-az")
                && !sort.equals("ten-za") && !sort.equals("nhanh-nhat")
                && !sort.equals("lau-nhat") && !sort.equals("de-nhat")
                && !sort.equals("kho-nhat"))) {
            sort = "mac-dinh";
        }
        int maxTime = 0;
        try {
            String mt = request.getParameter("maxTime");
            if (mt != null) {
                maxTime = Integer.parseInt(mt.trim());
            }
        } catch (NumberFormatException e) {
            maxTime = 0;
        }
        if (maxTime < 0) {
            maxTime = 0;
        }
        String difficulty = request.getParameter("difficulty");
        if (difficulty == null) {
            difficulty = "";
        }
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
        boolean isFav = false;
        if (fav != null && !fav.trim().isEmpty()) {
            isFav = true;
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
        // Chi mon da duyet (status=true) moi hien o noi cong khai (trang chu,
        // 1 danh muc, tim kiem). Mon cho duyet chi chu mon + admin thay duoc
        // (o "Mon cua toi" / "Quan tri"). Nhanh yeu thich giu nguyen vi chi
        // chua mon chinh nguoi do chon luu. Loc truoc khi sap xep + phan trang
        // de tong so mon + so trang tinh dung.
        if (!isFav) {
            lstRecipe = onlyApproved(lstRecipe);
        }
        // Sap xep + loc (chi o che do danh sach: 1 danh muc / tim kiem /
        // yeu thich). Lam truoc khi phan trang de tong so mon + so trang
        // tinh tren danh sach da loc; trang chu nhom theo danh muc giu nguyen.
        if (paginate) {
            lstRecipe = applySortFilter(lstRecipe, sort, maxTime, difficulty);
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
        request.setAttribute("sort", sort);
        request.setAttribute("maxTime", maxTime);
        request.setAttribute("difficulty", difficulty);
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
        // Giu ca sap xep + loc khi chuyen trang (chi ghi khi khac mac dinh).
        if (!"mac-dinh".equals(sort)) {
            pageQuery.append("sort=").append(URLEncoder.encode(sort, StandardCharsets.UTF_8)).append("&");
        }
        if (maxTime > 0) {
            pageQuery.append("maxTime=").append(maxTime).append("&");
        }
        if (!difficulty.isEmpty()) {
            pageQuery.append("difficulty=").append(URLEncoder.encode(difficulty, StandardCharsets.UTF_8)).append("&");
        }
        request.setAttribute("pageQuery", pageQuery.toString());
        // Top 4 mon xem nhieu nhat (chi mon da duyet) cho muc
        // "Mon xem nhieu nhat" o trang chu (body.jsp chi hien muc nay
        // o che do trang chu nhom theo danh muc).
        request.setAttribute("lstTopViewed", Database.getRecipeDao().findTopViewed(4));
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

    // Chi giu mon da duyet (status=true). Mon cho duyet (status=false)
    // khong hien o noi cong khai; body.jsp van co dieu kien status==true
    // lam lop phong thu thu hai.
    private List<Recipe> onlyApproved(List<Recipe> list) {
        List<Recipe> out = new ArrayList<>();
        if (list != null) {
            for (Recipe r : list) {
                if (r.isStatus()) out.add(r);
            }
        }
        return out;
    }

    // Thu tu do kho: De < Trung binh < Kho (de sap xep theo do kho).
    private static int difficultyRank(String d) {
        if ("Dễ".equals(d)) return 1;
        if ("Trung bình".equals(d)) return 2;
        if ("Khó".equals(d)) return 3;
        return 99;
    }

    // Loc + sap xep danh sach mon (lam o controller, DAO giu nguyen):
    // - loc: chi giu mon co time <= maxTime (neu maxTime > 0) va difficulty
    //   khop (neu co chon).
    // - sap xep: ten A->Z dung Collator tieng Viet (co dau sap dung thu tu,
    //   vd "đ" sau "d"), ten Z->A, thoi gian tang/giam, do kho de->kho /
    //   kho->de. Mac dinh giu nguyen thu tu trong DB (theo id).
    // List.sort on dinh (stable) nen mon bang nhau ve khoa sap xep van giu
    // thu tu cu.
    private List<Recipe> applySortFilter(List<Recipe> list, String sort, int maxTime, String difficulty) {
        List<Recipe> out = new ArrayList<>();
        if (list != null) {
            for (Recipe r : list) {
                if (maxTime > 0 && r.getTime() > maxTime) continue;
                if (difficulty != null && !difficulty.isEmpty() && !difficulty.equals(r.getDifficulty())) continue;
                out.add(r);
            }
        }
        Collator vi = Collator.getInstance(new Locale("vi", "VN"));
        switch (sort) {
            case "ten-az":
                out.sort((a, b) -> vi.compare(a.getName(), b.getName()));
                break;
            case "ten-za":
                out.sort((a, b) -> vi.compare(b.getName(), a.getName()));
                break;
            case "nhanh-nhat":
                out.sort(Comparator.comparingInt(Recipe::getTime));
                break;
            case "lau-nhat":
                out.sort((a, b) -> Integer.compare(b.getTime(), a.getTime()));
                break;
            case "de-nhat":
                out.sort(Comparator.comparingInt(r -> difficultyRank(r.getDifficulty())));
                break;
            case "kho-nhat":
                out.sort((a, b) -> Integer.compare(difficultyRank(b.getDifficulty()), difficultyRank(a.getDifficulty())));
                break;
            default:
                break;
        }
        return out;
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
