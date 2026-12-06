/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Băm mật khẩu bằng SHA-256 + salt ngẫu nhiên (chỉ dùng thư viện chuẩn
 * của JDK, không cần thêm jar). Định dạng lưu trong cột users.password:
 * "saltHex$hashHex" — salt 16 byte (32 ký tự hex) + "$" + hash SHA-256
 * (64 ký tự hex) = 97 ký tự, vừa cột VARCHAR(100).
 * - hash(plain): tạo salt mới, trả về chuỗi "salt$hash" để lưu vào DB.
 * - verify(plain, stored): true nếu khớp. Tài khoản cũ lưu mật khẩu dạng
 *   chữ thường (không có "$") vẫn đăng nhập được (so sánh trực tiếp);
 *   UserImpl.findUser sẽ tự nâng cấp các tài khoản đó lên dạng hash ở
 *   lần đăng nhập đầu tiên sau khi đổi code.
 */
public class PasswordUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Băm mật khẩu mới: SHA-256(salt + password), trả về "saltHex$hashHex". */
    public static String hash(String plain) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return toHex(salt) + "$" + toHex(sha256(salt, plain));
    }

    /** Kiểm tra mật khẩu nhập vào với giá trị đã lưu (dạng hash hoặc chữ thường cũ). */
    public static boolean verify(String plain, String stored) {
        if (plain == null || stored == null) {
            return false;
        }
        int sep = stored.indexOf('$');
        if (sep < 0) {
            // Tài khoản cũ: mật khẩu lưu dạng chữ thường, so sánh trực tiếp.
            return stored.equals(plain);
        }
        byte[] salt = fromHex(stored.substring(0, sep));
        if (salt == null) {
            return false;
        }
        String calc = toHex(sha256(salt, plain));
        String expect = stored.substring(sep + 1);
        // So sánh không rò rỉ thời gian (tránh kẻ tấn công đoán từng ký tự).
        return MessageDigest.isEqual(calc.getBytes(StandardCharsets.UTF_8),
                                     expect.getBytes(StandardCharsets.UTF_8));
    }

    /** true nếu giá trị đã lưu là dạng hash "salt$hash" (không phải chữ thường cũ). */
    public static boolean isHashed(String stored) {
        return stored != null && stored.indexOf('$') > 0;
    }

    private static byte[] sha256(byte[] salt, String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            md.update(plain.getBytes(StandardCharsets.UTF_8));
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 khong co san", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        if (hex == null || hex.length() % 2 != 0) {
            return null;
        }
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) {
                return null;
            }
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }
}
