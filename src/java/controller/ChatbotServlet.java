/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.utils.Chatbot;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Chatbot tro ly Bep Viet (/chatbot, chi nhan POST).
 * Nhan tin nhan tu khung chat (footer.jsp gui bang fetch), goi
 * Chatbot.reply(message, session) de tao cau tra loi roi tra ve dang JSON:
 * {"reply": "..."} (cau tra loi la HTML, co link toi trang mon an).
 * Truyen session vao de bot nho duoc mon vua noi toi ("mon do...") va
 * cac mon da goi y ("goi y mon khac"). Khong can dang nhap, dung duoc
 * tren moi trang.
 */
@WebServlet(name = "ChatbotServlet", urlPatterns = {"/chatbot"})
public class ChatbotServlet extends HttpServlet {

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
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        String message = request.getParameter("message");
        // Truyen session de bot nho mon vua noi toi va mon da goi y.
        String reply = Chatbot.reply(message, request.getSession(true));
        try (PrintWriter out = response.getWriter()) {
            out.print("{\"reply\":\"" + escapeJson(reply) + "\"}");
        }
    }

    /**
     * Handles the HTTP <code>GET</code> method.
     * Chatbot chi dung qua POST (tu khung chat); mo truc tiep URL thi ve trang chu.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("home");
    }

    // Escape chuoi de dua vao JSON (" \ va ky tu dieu khien).
    // Cau tra loi dung ngoac don trong the <a> nen thuong khong co dau " de escape.
    private String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
