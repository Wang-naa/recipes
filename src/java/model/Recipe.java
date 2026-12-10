/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Cong thuc nau an. Anh xa tu Product cua project shopping mau:
 * price -> time (phut), quantity -> servings (khau phan),
 * status (boolean) giu nguyen, them difficulty, description, ingredients, steps.
 * Truong image luu URL anh (http...) hoac ten file trong assets/images/.
 * ingredients / steps: cac muc cach nhau boi dau ";" (vd: "500g thit bo;1 cu hanh tay;...").
 */
public class Recipe {
    int id;
    int id_category;
    // id nguoi dang mon nay (id_user trong DB). 0 = mon mau cua web (NULL
    // trong DB, ResultSet.getInt doc NULL thanh 0) -> khong ai xoa duoc.
    int id_user;
    String image;
    String name;
    int time;
    int servings;
    String difficulty;
    String description;
    String ingredients;
    String steps;
    boolean status;
    // So luot xem trang chi tiet (cot luot_xem trong DB, mac dinh 0).
    // Tang 1 moi lan co nguoi mo trang chi tiet (RecipeServlet dem,
    // moi phien chi tinh 1 lan cho 1 mon de F5 khong lam so tang ao).
    int luot_xem;

    public Recipe(int id, int id_category, int id_user, String image, String name, int time, int servings, String difficulty, String description, String ingredients, String steps, boolean status, int luot_xem) {
        this.id = id;
        this.id_category = id_category;
        this.id_user = id_user;
        this.image = image;
        this.name = name;
        this.time = time;
        this.servings = servings;
        this.difficulty = difficulty;
        this.description = description;
        this.ingredients = ingredients;
        this.steps = steps;
        this.status = status;
        this.luot_xem = luot_xem;
    }

    public int getId() {
        return id;
    }

    public int getId_category() {
        return id_category;
    }

    public int getId_user() {
        return id_user;
    }

    public String getImage() {
        return image;
    }

    public String getName() {
        return name;
    }

    public int getTime() {
        return time;
    }

    public int getServings() {
        return servings;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getDescription() {
        return description;
    }

    public String getIngredients() {
        return ingredients;
    }

    public String getSteps() {
        return steps;
    }

    public boolean isStatus() {
        return status;
    }

    public int getLuot_xem() {
        return luot_xem;
    }

}
