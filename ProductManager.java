import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public final class ProductManager {
    private final List<Product> products = new ArrayList<>();
    public List<Product> all() { return Collections.unmodifiableList(products); }
    public Product find(int id) {
        for (Product p:products) if (p.id==id) return p;
        return null;
    }
    public void add(Product p) {
        if (find(p.id)!=null) throw new IllegalArgumentException("Product ID already exists.");
        products.add(p);
    }
    public void delete(int id) {
        Product p=find(id);
        if (p==null) throw new IllegalArgumentException("Product not found.");
        products.remove(p);
    }
    public List<Product> searchName(String query) {
        List<Product> result=new ArrayList<>();
        for (Product p:products)
            if (p.name.toLowerCase().contains(query.toLowerCase())) result.add(p);
        return result;
    }
    public List<Product> byCategory(String category) {
        List<Product> result=new ArrayList<>();
        for (Product p:products)
            if (p.category.equalsIgnoreCase(category)) result.add(p);
        return result;
    }
}
