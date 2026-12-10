/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.dao;

import java.util.Map;

/**
 * DAO cho bang cam_xuc — cam xuc kieu Cookpad (😋/❤️/👏) thay cho danh
 * gia sao + binh luan. Moi tai khoan chi co toi da 1 cam xuc cho 1 mon
 * (UNIQUE id_recipe, id_user); bam lai cam xuc da chon thi bo, bam cam
 * xuc khac thi doi. Khong co model CamXuc rieng vi trang chi tiet chi
 * hien SO LUOT tung loai cam xuc (khong hien danh sach ai da bam) —
 * so luot dem bang SQL GROUP BY, cam xuc cua nguoi xem tra ve dang String.
 */
public interface CamXucDao {
    // So luot tung loai cam xuc cua 1 mon: {"ngon": n, "yeu": n, "tuyet": n}.
    // Loai chua co luot nao van co trong Map voi gia tri 0.
    public Map<String, Integer> getCounts(int id_recipe);
    // Cam xuc cua 1 nguoi cho 1 mon ("ngon"/"yeu"/"tuyet"), null neu chua bam.
    public String findLoai(int id_recipe, int id_user);
    // Bam cam xuc: chua co -> them; da bam dung loai do -> xoa (bo cam xuc);
    // da bam loai khac -> doi sang loai moi. Tra ve loai hien tai sau khi
    // bam (null neu vua bo), de biet nut nao dang duoc chon.
    public String react(int id_recipe, int id_user, String loai);
}
