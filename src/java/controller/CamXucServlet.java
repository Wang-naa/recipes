/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.User;

/**
 * Servlet nhan cam xuc kieu Cookpad (😋/❤️/👏) cho 1 mon. Chi POST;
 * GET redirect ve home. Yeu cau dang nhap (khach chi xem duoc so luot).
 * Bam xong redirect ve trang chi tiet (PRG) de F5 khong bam lai 2 lan.
 */
@WebServlet(name = "CamXucServlet", urlPatterns = {"/cam-xuc"})
public class CamXucServlet extends HttpServlet {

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
        // Chi nhan POST: GET (go truc tiep URL /cam-xuc) thi ve home.
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.sendRedirect("home");
            return;
        }
        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");
        int id = parseInt(request.getParameter("id"), -1);
        if (user == null) {
            response.sendRedirect("login");
            return;
        }
        if (id <= 0 || Database.getRecipeDao().find(id) == null) {
            response.sendRedirect("home");
            return;
        }
        // Chi nhan 3 loai cam xuc hop le; loai la thi ve lai trang mon.
        String loai = request.getParameter("loai");
        if (!"ngon".equals(loai) && !"yeu".equals(loai) && !"tuyet".equals(loai)) {
            response.sendRedirect("recipe?id=" + id);
            return;
        }
        // Bam / doi / bo cam xuc (CamXucImpl.react tu xu ly 3 truong hop).
        Database.getCamXucDao().react(id, user.getId(), loai);
        response.sendRedirect("recipe?id=" + id);
    }

    private int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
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
        processRequest(request, response);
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
