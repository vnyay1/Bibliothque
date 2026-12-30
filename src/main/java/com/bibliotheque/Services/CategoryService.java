package com.bibliotheque.Services;

import com.bibliotheque.dao.CategoryDao;
import com.bibliotheque.entity.Category;

import java.util.List;

// Règles des catégories
public class CategoryService {

    private final CategoryDao categoryDao = new CategoryDao();

    public Category addCategory(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (categoryDao.findByName(name.trim()).isPresent()) {
            throw new IllegalStateException("Cette catégorie existe déjà");
        }
        Category category = new Category(name.trim(), description);
        categoryDao.persist(category);
        return category;
    }

    public List<Category> listCategories() {
        return categoryDao.findAll();
    }

    // Important : le DAO supprime aussi les livres, donc on refuse si la catégorie n'est pas vide
    public void deleteCategory(Long id) {
        if (categoryDao.countBooks(id) > 0) {
            throw new IllegalStateException("La catégorie contient des livres, suppression impossible");
        }
        if (!categoryDao.delete(id)) {
            throw new IllegalArgumentException("Catégorie introuvable : " + id);
        }
    }
}
