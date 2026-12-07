package data.utils;

import data.dao.Database;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import jakarta.servlet.http.HttpSession;
import model.Recipe;

/**
 * Chatbot tro ly Bep Viet (rule-based, khong dung API ben ngoai).
 * Cach hoat dong: chuan hoa cau hoi (bo dau tieng Viet, chu thuong) roi
 * doi chieu voi tu khoa; khi can thi tra cuu database mon an qua RecipeDao
 * (findAll / findByCategory / search) va tra ve cau tra loi dang HTML
 * (co link toi trang chi tiet mon an).
 * Co tri nho ngan han qua session (giong cach web nho user da dang nhap):
 * nho mon vua noi toi ("chat_last_recipe") va cac mon da goi y
 * ("chat_suggested") de tra loi cau hoi tiep theo kieu "mon do lam mat
 * bao lau?", "nguyen lieu mon do gom gi?", "goi y mon khac".
 */
public class Chatbot {

    // Bo dau tieng Viet + chu thuong de so khop: "phở bò" va "pho bo" deu
    // thanh "pho bo", nguoi dung go co dau hay khong dau deu duoc.
    public static String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        n = n.replaceAll("\\p{M}", "");
        n = n.replace('đ', 'd').replace('Đ', 'D');
        return n.toLowerCase().trim();
    }

    private static boolean has(String nmsg, String... keys) {
        for (String k : keys) {
            if (nmsg.contains(k)) return true;
        }
        return false;
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // Link toi trang chi tiet (dung ngoac don de khoi phai escape trong JSON).
    private static String link(Recipe r) {
        return "<a href='recipe?id=" + r.getId() + "'>" + escapeHtml(r.getName()) + "</a>";
    }

    // Liet ke toi da 5 mon, kem thoi gian + do kho; thua thi bao so mon con lai.
    // Chi liet ke mon da duyet (status=true): mon cho duyet khong lo ra ngoai.
    private static String listDishes(String title, List<Recipe> list) {
        List<Recipe> approved = new ArrayList<>();
        if (list != null) {
            for (Recipe r : list) {
                if (r.isStatus()) approved.add(r);
            }
        }
        list = approved;
        if (list == null || list.isEmpty()) {
            return "Mình chưa tìm thấy món nào phù hợp. Bạn thử từ khác nhé.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(escapeHtml(title)).append("<br>");
        int n = Math.min(list.size(), 5);
        for (int i = 0; i < n; i++) {
            Recipe r = list.get(i);
            sb.append("• ").append(link(r))
              .append(" (").append(r.getTime()).append(" phút, ").append(escapeHtml(r.getDifficulty())).append(")<br>");
        }
        if (list.size() > 5) {
            sb.append("... và còn ").append(list.size() - 5).append(" món nữa. Bấm vào tên món để xem chi tiết nhé.");
        }
        return sb.toString();
    }

    private static List<Recipe> filterDifficulty(String diff) {
        List<Recipe> out = new ArrayList<>();
        List<Recipe> all = Database.getRecipeDao().findAll();
        if (all != null) {
            for (Recipe r : all) {
                if (diff.equals(r.getDifficulty())) out.add(r);
            }
        }
        return out;
    }

    private static List<Recipe> filterTime(int maxMinutes) {
        List<Recipe> out = new ArrayList<>();
        List<Recipe> all = Database.getRecipeDao().findAll();
        if (all != null) {
            for (Recipe r : all) {
                if (r.getTime() <= maxMinutes) out.add(r);
            }
        }
        return out;
    }

    private static String dishDetail(Recipe r) {
        StringBuilder sb = new StringBuilder();
        sb.append("<b>").append(escapeHtml(r.getName())).append("</b><br>")
          .append(escapeHtml(r.getDescription())).append("<br>")
          .append("Thời gian: ").append(r.getTime()).append(" phút • ")
          .append(r.getServings()).append(" khẩu phần • Độ khó: ").append(escapeHtml(r.getDifficulty())).append("<br>")
          .append("Xem chi tiết: ").append(link(r));
        return sb.toString();
    }

    // ---- Tri nho ngan han qua session ----
    // "chat_last_recipe": id mon vua noi toi (de hoi tiep "mon do...").
    // "chat_suggested": tap id cac mon da goi y (de "goi y mon khac" khong lap lai).
    private static Integer lastRecipeId(HttpSession session) {
        if (session == null) return null;
        Object o = session.getAttribute("chat_last_recipe");
        return (o instanceof Integer) ? (Integer) o : null;
    }

    private static Set<Integer> suggestedSet(HttpSession session) {
        if (session == null) return new HashSet<>();
        Object o = session.getAttribute("chat_suggested");
        if (o instanceof Set) {
            @SuppressWarnings("unchecked")
            Set<Integer> s = (Set<Integer>) o;
            return s;
        }
        return new HashSet<>();
    }

    private static void remember(HttpSession session, int recipeId, boolean markSuggested) {
        if (session == null) return;
        session.setAttribute("chat_last_recipe", recipeId);
        if (markSuggested) {
            Set<Integer> s = suggestedSet(session);
            s.add(recipeId);
            session.setAttribute("chat_suggested", s);
        }
    }

    // Chon ngau nhien 1 mon CHUA goi y (het 100 mon thi bat dau lai tu dau).
    // Chi chon mon da duyet.
    private static Recipe pickUnsuggested(List<Recipe> all, HttpSession session) {
        if (all == null || all.isEmpty()) return null;
        Set<Integer> suggested = suggestedSet(session);
        List<Recipe> fresh = new ArrayList<>();
        for (Recipe r : all) {
            if (r.isStatus() && !suggested.contains(r.getId())) fresh.add(r);
        }
        if (fresh.isEmpty()) {
            suggested.clear();
            fresh = new ArrayList<>();
            for (Recipe r : all) {
                if (r.isStatus()) fresh.add(r);
            }
        }
        if (fresh.isEmpty()) return null;
        return fresh.get(new Random().nextInt(fresh.size()));
    }

    private static Recipe findById(List<Recipe> all, int id) {
        if (all == null) return null;
        for (Recipe r : all) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    // Tim mon theo ten dai nhat xuat hien trong cau hoi (nhu cu).
    // Chi tim trong mon da duyet.
    private static Recipe findNamedDish(String nmsg, List<Recipe> all) {
        if (all == null) return null;
        Recipe best = null;
        int bestLen = 0;
        for (Recipe r : all) {
            if (!r.isStatus()) continue;
            String nname = normalize(r.getName());
            if (!nname.isEmpty() && nmsg.contains(nname) && nname.length() > bestLen) {
                best = r;
                bestLen = nname.length();
            }
        }
        return best;
    }

    // Cau hoi co dang chi ve mon vua noi khong: "mon do", "mon nay" hoac
    // tu "no" dung rieng le ("mon do lam mat bao lau?", "nguyen lieu cua no?").
    private static boolean refersToLastDish(String nmsg) {
        if (nmsg.contains("mon do") || nmsg.contains("mon nay")) return true;
        for (String w : nmsg.split("\\s+")) {
            if (w.equals("no")) return true;
        }
        return false;
    }

    // Tach chuoi ";" thanh danh sach muc (nguyen lieu / buoc lam trong DB).
    private static String[] splitSemi(String s) {
        if (s == null || s.trim().isEmpty()) return new String[0];
        return s.split(";");
    }

    // Tra loi dung 1 PHAN cua mon (nguyen lieu / cac buoc / thoi gian /
    // do kho / khau phan). Tra null neu cau hoi khong hoi phan nao cu the
    // (khi do goi dishDetail nhu cu).
    private static String answerPart(Recipe r, String nmsg) {
        String name = escapeHtml(r.getName());
        if (has(nmsg, "nguyen lieu", "gom nhung gi", "gom gi", "can nhung gi", "can gi")) {
            String[] items = splitSemi(r.getIngredients());
            if (items.length == 0) return "Món " + name + " chưa có danh sách nguyên liệu.";
            StringBuilder sb = new StringBuilder();
            sb.append("Nguyên liệu món <b>").append(name).append("</b>:<br>");
            for (String it : items) {
                sb.append("• ").append(escapeHtml(it.trim())).append("<br>");
            }
            sb.append("Xem chi tiết: ").append(link(r));
            return sb.toString();
        }
        if (has(nmsg, "cach lam", "cac buoc", "lam nhu the nao", "lam the nao", "nau nhu the nao", "buoc lam")) {
            String[] steps = splitSemi(r.getSteps());
            if (steps.length == 0) return "Món " + name + " chưa có các bước thực hiện.";
            StringBuilder sb = new StringBuilder();
            sb.append("Các bước làm món <b>").append(name).append("</b>:<br>");
            for (int i = 0; i < steps.length; i++) {
                sb.append(i + 1).append(". ").append(escapeHtml(steps[i].trim())).append("<br>");
            }
            sb.append("Xem chi tiết: ").append(link(r));
            return sb.toString();
        }
        if (has(nmsg, "bao lau", "mat bao lau", "bao nhieu phut", "thoi gian")) {
            return "Món " + name + " làm mất khoảng " + r.getTime() + " phút nhé.";
        }
        if (has(nmsg, "kho khong", "de khong", "kho hay de", "do kho")) {
            return "Món " + name + " có độ khó: " + escapeHtml(r.getDifficulty()) + ".";
        }
        if (has(nmsg, "may nguoi", "khau phan", "cho may nguoi", "an duoc may")) {
            return "Món " + name + " đủ cho " + r.getServings() + " người ăn nhé.";
        }
        return null;
    }

    // Chao hoi: "xin chao"/"hello" thi chua trong cau; "chao"/"hi"/"hey" thi
    // phai la 1 tu rieng (de "chinh" trong "món chính" khong bi nhan nham
    // thanh "hi", va "cháo" trong "cháo gà" khong bi nhan nham thanh "chào"
    // — mon "cháo gà" da duoc bat o buoc tim ten mon truoc do).
    private static boolean isGreeting(String nmsg) {
        if (nmsg.contains("xin chao") || nmsg.contains("hello")) return true;
        for (String w : nmsg.split("\\s+")) {
            if (w.equals("chao") || w.equals("hi") || w.equals("hey")) return true;
        }
        return false;
    }

    // Tim mon tuong tu theo ten mon (chi khop TEN, khop theo TU rieng le de
    // tranh goi y lan man: "cá" chi khop mon co tu "cá" trong ten, khong khop
    // "canh" hay "câu"). Vd: hoi "gà rán" (khong co trong menu) -> goi y cac
    // mon co "gà" trong ten. So khop sau khi bo dau nen go khong dau cung duoc.
    private static boolean nameHasWord(Recipe r, String w) {
        for (String part : normalize(r.getName()).split("\\s+")) {
            if (part.equals(w)) return true;
        }
        return false;
    }

    private static List<Recipe> searchByWords(String nmsg) {
        java.util.Set<String> stop = new java.util.HashSet<>(java.util.Arrays.asList(
            "mon", "lam", "nau", "cho", "toi", "muon", "an", "gi", "nao", "co",
            "khong", "la", "va", "cua", "mot", "cai", "tim", "hoi", "ban", "minh",
            "duoc", "the", "sao", "ma", "thi", "nhe", "nha", "oi", "a", "em",
            "anh", "chi", "cach", "xin", "chao", "hello", "hi", "hey", "giup",
            "goi", "y", "hom", "nay", "ngon", "ngau", "nhien", "de", "kho",
            "nhanh", "phut", "it", "thoi", "gian"));
        List<Recipe> all = Database.getRecipeDao().findAll();
        List<Recipe> out = new ArrayList<>();
        if (all == null) return out;
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (String w : nmsg.split("\\s+")) {
            if (w.length() < 2 || stop.contains(w)) continue;
            for (Recipe r : all) {
                if (!r.isStatus()) continue;
                if (seen.contains(r.getId())) continue;
                if (nameHasWord(r, w)) {
                    seen.add(r.getId());
                    out.add(r);
                }
            }
        }
        return out;
    }

    // Khong co session (vd goi truc tiep): bot van tra loi nhu cu, chi khong
    // nho duoc mon vua noi / mon da goi y.
    public static String reply(String message) {
        return reply(message, null);
    }

    public static String reply(String message, HttpSession session) {
        String nmsg = normalize(message);
        if (nmsg.isEmpty()) {
            return "Bạn muốn hỏi món gì? Thử gõ tên món (vd: phở bò), hoặc hỏi 'món chay', 'món dễ làm', 'gợi ý món ngon'.";
        }
        List<Recipe> all = Database.getRecipeDao().findAll();
        // 0. "goi y mon khac" / "mon khac" -> goi y 1 mon CHUA goi y (dat
        // truoc buoc goi y ngau nhien vi cau nay cung chua "goi y").
        if (has(nmsg, "mon khac", "doi mon", "mon nao khac")) {
            Recipe r = pickUnsuggested(all, session);
            if (r == null) return "Hiện chưa có món nào trong web.";
            remember(session, r.getId(), true);
            return "Thử món này nữa nhé: " + link(r) + " (" + r.getTime() + " phút, " + escapeHtml(r.getDifficulty()) + "). " + escapeHtml(r.getDescription()) + " Bấm vào tên món để xem nguyên liệu và các bước nhé.";
        }
        // 1. Mon muc tieu: ten mon trong cau hoi (chon ten dai nhat khop,
        // vd "bun bo hue chay" thang "bun bo hue"), hoac "mon do/nay/no"
        // thi lay mon vua noi trong session. Co mon muc tieu thi tra loi
        // dung phan duoc hoi (nguyen lieu / buoc / thoi gian / do kho /
        // khau phan), khong thi tra chi tiet nhu cu.
        Recipe target = findNamedDish(nmsg, all);
        if (target == null && refersToLastDish(nmsg)) {
            Integer lastId = lastRecipeId(session);
            if (lastId != null) target = findById(all, lastId);
            if (target == null) {
                return "Bạn đang hỏi món nào vậy? Thử gõ tên món trước (vd: phở bò) rồi hỏi tiếp 'món đó làm mất bao lâu?' nhé.";
            }
        }
        if (target != null) {
            String part = answerPart(target, nmsg);
            remember(session, target.getId(), false);
            if (part != null) return part;
            return dishDetail(target);
        }
        // 2. Liet ke theo danh muc (kiem tra "trang mieng" truoc "tra" de
        // "tráng miệng" khong bi nhan nham sang nhom do uong).
        if (has(nmsg, "mon chay", "chay")) {
            return listDishes("Các món chay:", Database.getRecipeDao().findByCategory(2));
        }
        if (has(nmsg, "mon chinh")) {
            return listDishes("Các món chính:", Database.getRecipeDao().findByCategory(1));
        }
        if (has(nmsg, "trang mieng", "che ", "banh ngot", "mon ngot")) {
            return listDishes("Các món tráng miệng:", Database.getRecipeDao().findByCategory(3));
        }
        if (has(nmsg, "do uong", "nuoc", "tra ", "tra", "sinh to", "ca phe")) {
            return listDishes("Các món đồ uống:", Database.getRecipeDao().findByCategory(4));
        }
        if (has(nmsg, "mon an vat", "an vat")) {
            return listDishes("Các món ăn vặt:", Database.getRecipeDao().findByCategory(5));
        }
        // 3. Loc theo do kho.
        if (has(nmsg, "de lam", "de nau", "don gian", "mon de")) {
            return listDishes("Các món dễ làm:", filterDifficulty("Dễ"));
        }
        if (has(nmsg, "mon kho", "kho lam")) {
            return listDishes("Các món khó:", filterDifficulty("Khó"));
        }
        // 4. Loc mon nhanh (30 phut tro xuong).
        if (has(nmsg, "nhanh", "duoi 30 phut", "30 phut", "it thoi gian")) {
            return listDishes("Các món làm nhanh (30 phút trở xuống):", filterTime(30));
        }
        // 5. Goi y ngau nhien 1 mon (uu tien mon chua goi y, de "goi y
        // mon khac" sau do khong lap lai).
        if (has(nmsg, "goi y", "hom nay an gi", "an gi", "mon ngon", "ngau nhien", "khong biet an gi")) {
            Recipe r = pickUnsuggested(all, session);
            if (r == null) return "Hiện chưa có món nào trong web.";
            remember(session, r.getId(), true);
            return "Hôm nay thử món này nhé: " + link(r) + " (" + r.getTime() + " phút, " + escapeHtml(r.getDifficulty()) + "). " + escapeHtml(r.getDescription()) + " Bấm vào tên món để xem nguyên liệu và các bước nhé.";
        }
        // 6. Chao hoi.
        if (isGreeting(nmsg)) {
            return "Xin chào! Mình là trợ lý Bếp Việt. Bạn muốn tìm món gì? Thử hỏi 'món chay', 'phở bò', 'món dễ làm' hoặc 'gợi ý món ngon' nhé.";
        }
        // 7. Huong dan su dung.
        if (has(nmsg, "giup", "help", "huong dan", "lam duoc gi", "chuc nang", "ban la ai")) {
            return "Mình có thể giúp bạn:<br>• Tìm món theo tên: gõ 'phở bò', 'bún chả'...<br>• Hỏi chi tiết món: 'nguyên liệu phở bò gồm gì', 'cách làm bún chả', 'phở bò làm mất bao lâu'<br>• Hỏi tiếp món vừa nói: 'món đó làm mất bao lâu?', 'nguyên liệu món đó gồm gì?'<br>• Liệt kê theo nhóm: 'món chay', 'món chính', 'tráng miệng', 'đồ uống', 'món ăn vặt'<br>• Món dễ/khó: 'món dễ làm', 'món khó'<br>• Món nhanh: 'món nhanh', 'dưới 30 phút'<br>• Gợi ý ngẫu nhiên: 'gợi ý món ngon', 'hôm nay ăn gì', 'gợi ý món khác'";
        }
        // 8. Tim theo tu khoa (ten / mo ta / nguyen lieu) qua DAO.
        // Chi tinh mon da duyet: neu DAO chi tra ve mon cho duyet thi
        // coi nhu khong tim thay va roi xuong buoc 9 (goi y theo tu) thay
        // vi tra ve danh sach rong.
        List<Recipe> found = Database.getRecipeDao().search(message.trim());
        boolean hasApproved = false;
        if (found != null) {
            for (Recipe r : found) {
                if (r.isStatus()) { hasApproved = true; break; }
            }
        }
        if (hasApproved) {
            return listDishes("Mình tìm thấy các món này:", found);
        }
        // 9. Mon khong co trong menu: goi y cac mon lien quan theo tung tu
        // co nghia trong cau hoi (vd "gà rán" -> goi y cac mon ga).
        List<Recipe> similar = searchByWords(nmsg);
        if (similar != null && !similar.isEmpty()) {
            return listDishes("Mình chưa có món '" + message.trim() + "' trong thực đơn. Các món liên quan:", similar);
        }
        // 10. Khong hieu: goi y cach hoi + nhac co the tu dang mon moi.
        return "Mình chưa hiểu lắm. Bạn thử hỏi 'món chay', 'phở bò', 'món dễ làm', 'món nhanh' hoặc 'gợi ý món ngon' nhé. Nếu món bạn cần chưa có trong thực đơn, bạn có thể tự đăng món mới bằng nút '+ Thêm công thức' ở trên.";
    }
}
