package OtherSystems;

import Structures.AVLTree;
import Models.Product;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryService {
    private CategoryRegistry categoryRegistry;
    private Map<String, Product> productLookupMap;
    private FileStorageService fileStorageService;

    public InventoryService(CategoryRegistry categoryRegistry,
                            Map<String, Product> productLookupMap,
                            FileStorageService fileStorageService) {
        this.categoryRegistry = (categoryRegistry != null) ? categoryRegistry : new CategoryRegistry();
        this.productLookupMap = (productLookupMap != null) ? productLookupMap : new HashMap<>();
        this.fileStorageService = fileStorageService;
    }

    public CategoryRegistry getCategoryRegistry() { return categoryRegistry; }
    public void setCategoryRegistry(CategoryRegistry categoryRegistry) { this.categoryRegistry = categoryRegistry; }

    public Map<String, Product> getProductLookupMap() { return productLookupMap; }
    public void setProductLookupMap(Map<String, Product> productLookupMap) { this.productLookupMap = productLookupMap; }

    public FileStorageService getFileStorageService() { return fileStorageService; }
    public void setFileStorageService(FileStorageService fileStorageService) { this.fileStorageService = fileStorageService; }

    public boolean addProduct(Product product) {
        if (product == null || product.getProductID() == null || product.getProductID().trim().isEmpty()) {
            return false;
        }
        String category = (product.getCategoryName() == null || product.getCategoryName().trim().isEmpty())
                ? "General" : product.getCategoryName().trim();
        product.setCategoryName(category);

        // If updating an existing product whose category changed, remove from old tree first
        Product existing = productLookupMap.get(product.getProductID());
        if (existing != null && !existing.getCategoryName().equals(category)) {
            AVLTree oldTree = categoryRegistry.getCategoryTree(existing.getCategoryName());
            if (oldTree != null) {
                oldTree.delete(existing.getProductID());
            }
        }

        AVLTree tree = categoryRegistry.createCategory(category);
        tree.insert(product);
        productLookupMap.put(product.getProductID(), product);

        persist();
        return true;
    }

    public boolean updateProductPrice(String productID, double newPricePerKilo) {
        if (newPricePerKilo < 0) return false;
        Product p = productLookupMap.get(productID);
        if (p == null) return false;

        p.setPricePerKilo(newPricePerKilo);
        persist();
        return true;
    }

    public boolean updateProductStock(String productID, double newWeightKg) {
        if (newWeightKg < 0) return false;
        Product p = productLookupMap.get(productID);
        if (p == null) return false;

        p.setWeightKg(newWeightKg);
        persist();
        return true;
    }

    public boolean removeProduct(String productID) {
        Product removed = productLookupMap.remove(productID);
        if (removed == null) return false;

        AVLTree tree = categoryRegistry.getCategoryTree(removed.getCategoryName());
        if (tree != null) {
            tree.delete(productID);
        }
        persist();
        return true;
    }

    public List<Product> filterByRange(String categoryName, double minPrice, double maxPrice) {
        List<Product> results = new ArrayList<>();
        if (categoryName == null || categoryName.trim().isEmpty() || "All".equalsIgnoreCase(categoryName.trim())) {
            for (String cat : categoryRegistry.listCategories()) {
                AVLTree tree = categoryRegistry.getCategoryTree(cat);
                if (tree != null) {
                    results.addAll(tree.rangeQuery(minPrice, maxPrice));
                }
            }
        } else {
            AVLTree tree = categoryRegistry.getCategoryTree(categoryName.trim());
            if (tree != null) {
                results.addAll(tree.rangeQuery(minPrice, maxPrice));
            }
        }
        return results;
    }

    public List<Product> getSortedListings(String categoryName) {
        List<Product> results = new ArrayList<>();
        if (categoryName == null || categoryName.trim().isEmpty() || "All".equalsIgnoreCase(categoryName.trim())) {
            for (String cat : categoryRegistry.listCategories()) {
                AVLTree tree = categoryRegistry.getCategoryTree(cat);
                if (tree != null) {
                    results.addAll(tree.inOrderTraversal());
                }
            }
        } else {
            AVLTree tree = categoryRegistry.getCategoryTree(categoryName.trim());
            if (tree != null) {
                results.addAll(tree.inOrderTraversal());
            }
        }
        return results;
    }

    private void persist() {
        if (fileStorageService != null) {
            fileStorageService.saveProducts(categoryRegistry);
        }
    }
}