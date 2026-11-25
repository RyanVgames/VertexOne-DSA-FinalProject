import javax.swing.SwingUtilities;
public class Main {
    public static void main(String[] args) {
        ProductManager manager = new ProductManager();
        Product rice = new Product(101,"Rice","Grains",50.0,1.0,100,"F001");
        rice.description="Freshly harvested rice";
        manager.add(rice);
        Product mango = new Product(102,"Mango","Fruits",120.0,1.0,50,"F002");
        mango.description="Fresh mangoes";
        manager.add(mango);
        SwingUtilities.invokeLater(() -> new AgriculturalProductGUI(manager).setVisible(true));
    }
}
