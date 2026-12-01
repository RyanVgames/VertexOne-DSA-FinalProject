package OtherSystems;

import Structures.AVLTree;
import Models.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CategoryRegistry {
    private Map<String, AVLTree> categoryTrees;

    public CategoryRegistry() {
        this.categoryTrees = new LinkedHashMap<>();
    }

    public Map<String, AVLTree> getCategoryTrees() { return categoryTrees; }
    public void setCategoryTrees(Map<String, AVLTree> categoryTrees) {
        this.categoryTrees = (categoryTrees != null) ? categoryTrees : new LinkedHashMap<>();
    }

    public AVLTree createCategory(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            categoryName = "General";
        }
        String key = categoryName.trim();
        categoryTrees.putIfAbsent(key, new AVLTree());
        return categoryTrees.get(key);
    }

    public AVLTree getCategoryTree(String categoryName) {
        if (categoryName == null) return null;
        return categoryTrees.get(categoryName.trim());
    }

    public List<String> listCategories() {
        return new ArrayList<>(categoryTrees.keySet());
    }

    public List<Product> searchAcrossCategories(String keyword) {
        List<Product> results = new ArrayList<>();
        String q = (keyword == null) ? "" : keyword.trim().toLowerCase();

        for (AVLTree tree : categoryTrees.values()) {
            for (Product p : tree.inOrderTraversal()) {
                if (q.isEmpty()
                        || p.getProductID().toLowerCase().contains(q)
                        || p.getProductName().toLowerCase().contains(q)
                        || p.getCategoryName().toLowerCase().contains(q)) {
                    results.add(p);
                }
            }
        }
        return results;
    }
}
