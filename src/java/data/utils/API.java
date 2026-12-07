/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.utils;

/**
 * Tien ich xu ly ten (giu nguyen nhu project shopping mau).
 */
public class API {
    public static String getName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        String[] a = fullName.trim().split("\\s+");
        return a[a.length - 1];
    }
}
