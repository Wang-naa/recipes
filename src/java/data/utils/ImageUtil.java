/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.utils;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import javax.imageio.ImageIO;
import jakarta.servlet.http.Part;

/**
 * Xu ly anh upload: doc file anh nguoi dung gui len (JPG/PNG/GIF...),
 * doi sang WebP (toi da 800px ngang) roi luu vao thu muc anh cua web.
 * Chi dung ImageIO cua JDK + plugin WebP (webp-imageio-0.1.6.jar trong
 * WEB-INF/lib): khong import truc tiep class cua plugin, ImageIO tu
 * tim writer "webp" qua ServiceLoader khi jar co tren classpath.
 */
public class ImageUtil {

    // Anh mac dinh khi nguoi dung khong upload anh (file local trong web/assets/images/).
    public static final String DEFAULT_IMAGE = "mac-dinh.webp";
    // Anh upload se thu nho ve toi da 800px ngang (du hien thi, file nhe).
    public static final int MAX_WIDTH = 800;

    // slug ten mon thanh ten file: bo dau tieng Viet, đ->d, chu thuong,
    // ky tu khac chu/so thanh '-'. Vd "Phở bò" -> "pho-bo".
    public static String slug(String name) {
        if (name == null) {
            return "mon-an";
        }
        String s = Normalizer.normalize(name, Normalizer.Form.NFD);
        s = s.replaceAll("\\p{M}", "").replace("đ", "d").replace("Đ", "D");
        s = s.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return s.isEmpty() ? "mon-an" : s;
    }

    // Luu file anh upload (Part "imageFile") thanh file WebP trong uploadDir.
    // Tra ve ten file (vd "pho-bo.webp") de luu vao DB, hoac null neu:
    // khong co file, file rong, khong phai anh, anh khong doc duoc.
    // Ten file trung thi them -2, -3... de khong ghi de anh cua mon khac.
    public static String saveAsWebp(Part part, String dishName, String uploadDir) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return null;
        }
        String contentType = part.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return null;
        }
        BufferedImage src;
        try (InputStream in = part.getInputStream()) {
            src = ImageIO.read(in);
        }
        if (src == null) {
            return null;
        }
        // Thu nho neu rong hon MAX_WIDTH (giu ty le), doi sang RGB
        // (anh JPG/PNG trong suot ve nen trang cho gon nhe).
        int w = src.getWidth();
        int h = src.getHeight();
        if (w > MAX_WIDTH) {
            h = h * MAX_WIDTH / w;
            w = MAX_WIDTH;
        }
        BufferedImage rgb = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.drawImage(src, 0, 0, w, h, java.awt.Color.WHITE, null);
        g.dispose();

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String base = slug(dishName);
        String fileName = base + ".webp";
        File out = new File(dir, fileName);
        int n = 2;
        while (out.exists()) {
            fileName = base + "-" + n + ".webp";
            out = new File(dir, fileName);
            n++;
        }
        // Ghi WebP: can plugin webp-imageio trong WEB-INF/lib, neu khong
        // co writer thi ImageIO.write tra ve false.
        boolean ok = ImageIO.write(rgb, "webp", out);
        if (!ok) {
            return null;
        }
        return fileName;
    }

    // Xoa 1 file anh local cu (chi file trong thu muc anh, khong xoa anh
    // mac dinh mac-dinh.webp va khong xoa link http). Dung khi sua mon
    // va nguoi dung upload anh moi thay anh cu.
    public static void deleteLocalImage(String image, String uploadDir) {
        if (image == null || image.isEmpty()
                || image.startsWith("http")
                || image.equals(DEFAULT_IMAGE)) {
            return;
        }
        File f = new File(uploadDir, image);
        if (f.exists()) {
            f.delete();
        }
    }
}
