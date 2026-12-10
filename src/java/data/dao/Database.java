/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.dao;

import data.impl.CamXucImpl;
import data.impl.CategoryImpl;
import data.impl.RecipeImpl;
import data.impl.UserImpl;

/**
 * Factory DAO (giu nguyen cau truc project shopping mau, Product -> Recipe).
 */
public class Database {
    public static CategoryDao getCategoryDao() {
        return new CategoryImpl();
    }

    public static RecipeDao getRecipeDao() {
        return new RecipeImpl();
    }

    public static UserDao getUserDao() {
        return new UserImpl();
    }

    public static CamXucDao getCamXucDao() {
        return new CamXucImpl();
    }
}
