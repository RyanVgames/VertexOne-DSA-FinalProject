import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
public class AgriculturalProductGUI extends JFrame {
    private final ProductManager manager;
    private final JTextField id=new JTextField(), name=new JTextField(), farmer=new JTextField();
    private final JTextField price=new JTextField(), weight=new JTextField(), stock=new JTextField();
    private final JTextField unit=new JTextField("kg"), minimum=new JTextField("1");
    private final JTextArea description=new JTextArea(3,20);
    private final JComboBox<String> category=new JComboBox<>(new String[]{
        "Fruits","Vegetables","Grains","Root Crops","Livestock","Poultry","Others","Grains & Root Crops","Industrial / Copra"});
    private final DefaultTableModel model=new DefaultTableModel(new String[]{
        "ID","Name","Category","Farmer ID","Price","Weight kg","Stock","Unit","Min Order","Description"},0) {
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);
    public AgriculturalProductGUI(ProductManager manager) {
        this.manager=manager;
        setTitle("Agricultural Product Management");
        setSize(1150,680); setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JLabel heading=new JLabel("AGRICULTURAL PRODUCT MANAGEMENT",SwingConstants.CENTER);
        heading.setOpaque(true); heading.setBackground(new Color(35,110,65));
        heading.putClientProperty("agrilink.brand",true); heading.setForeground(Color.WHITE); heading.setFont(new Font("Arial",Font.BOLD,22));
        heading.setBorder(BorderFactory.createEmptyBorder(16,8,16,8));
        add(heading,BorderLayout.NORTH);
        JPanel fields=new JPanel(new GridLayout(0,2,6,6));
        addField(fields,"Product ID",id); addField(fields,"Product Name",name);
        addField(fields,"Category",category); addField(fields,"Farmer/Supplier ID",farmer);
        addField(fields,"Price per Unit",price); addField(fields,"Weight (kg)",weight);
        addField(fields,"Available Stock",stock); addField(fields,"Unit",unit);
        addField(fields,"Minimum Order",minimum);
        JPanel left=new JPanel(new BorderLayout(8,8));
        left.setPreferredSize(new Dimension(380,600));
        left.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        left.add(fields,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout(5,5));
        center.add(new JLabel("Description"),BorderLayout.NORTH);
        description.setLineWrap(true); description.setWrapStyleWord(true);
        center.add(new JScrollPane(description),BorderLayout.CENTER);
        left.add(center,BorderLayout.CENTER);
        JPanel buttons=new JPanel(new GridLayout(0,2,6,6));
        addButton(buttons,"Add Product",this::addProduct);
        addButton(buttons,"Edit Product",this::editProduct);
        addButton(buttons,"Delete Product",this::deleteProduct);
        addButton(buttons,"Search by ID",this::searchId);
        addButton(buttons,"Search by Name",this::searchName);
        addButton(buttons,"Display All",this::displayAll);
        addButton(buttons,"Filter Category",this::filterCategory);
        addButton(buttons,"Restock",this::restock);
        addButton(buttons,"Clear Fields",this::clearFields);
        left.add(buttons,BorderLayout.SOUTH);
        add(left,BorderLayout.WEST);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); table.setRowHeight(32);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow()>=0) {
                int row=table.convertRowIndexToModel(table.getSelectedRow());
                Product p=manager.find((Integer)model.getValueAt(row,0));
                if (p!=null) fill(p);
            }
        });
        add(new JScrollPane(table),BorderLayout.CENTER);
        displayAll();
        addWindowListener(new java.awt.event.WindowAdapter(){public void windowActivated(java.awt.event.WindowEvent e){displayAll();}});
    }
    private void addField(JPanel panel,String label,JComponent input){
        panel.add(new JLabel(label+":")); panel.add(input);
    }
    private void addButton(JPanel panel,String label,Runnable action){
        JButton b=new JButton(label); b.addActionListener(e -> action.run()); panel.add(b);
    }
    private void message(String msg){JOptionPane.showMessageDialog(table,msg);}
    private int productId(){return Integer.parseInt(id.getText().trim());}
    private Product readProduct(){
        int productId=productId();
        String productName=name.getText().trim(), farmerId=farmer.getText().trim();
        double p=Double.parseDouble(price.getText().trim());
        double w=Double.parseDouble(weight.getText().trim());
        int s=Integer.parseInt(stock.getText().trim());
        int min=Integer.parseInt(minimum.getText().trim());
        if(productId<0 || productName.isEmpty() || farmerId.isEmpty()
           || !Double.isFinite(p) || p<0 || !Double.isFinite(w) || w<0 || s<0 || min<1
           || unit.getText().trim().isEmpty())
            throw new IllegalArgumentException("Please enter valid product information.");
        Product product=new Product(productId,productName,(String)category.getSelectedItem(),p,w,s,farmerId);
        product.unit=unit.getText().trim(); product.minimumOrder=min;
        product.description=description.getText().trim();
        return product;
    }
    private void addProduct(){
        try { manager.add(readProduct()); displayAll(); clearFields(); message("Product added."); }
        catch(IllegalArgumentException ex){message(ex.getMessage());}
    }
    private void editProduct(){
        try {
            Product replacement=readProduct(); Product p=manager.find(replacement.id);
            if(p==null){message("Product not found.");return;}
            if(!p.farmerId.equals(replacement.farmerId)){
                message("Farmer ID cannot be changed after creation.");return;
            }
            p.name=replacement.name; p.category=replacement.category; p.price=replacement.price;
            p.weightKg=replacement.weightKg; p.stock=replacement.stock;
            p.minimumOrder=replacement.minimumOrder; p.unit=replacement.unit;
            p.description=replacement.description;
            displayAll(); message("Product updated.");
        } catch(IllegalArgumentException ex){message(ex.getMessage());}
    }
    private void deleteProduct(){
        try {
            int productId=productId();
            if(manager.find(productId)==null){message("Product not found.");return;}
            if(JOptionPane.showConfirmDialog(table,"Delete product "+productId+"?",
                    "Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                manager.delete(productId); displayAll(); clearFields(); message("Product deleted.");
            }
        } catch(IllegalArgumentException ex){message(ex.getMessage());}
    }
    private void searchId(){
        try { Product p=manager.find(productId());
            if(p==null){showRows(java.util.Collections.emptyList());message("Product not found.");}
            else {showRows(java.util.Collections.singletonList(p));fill(p);}
        } catch(IllegalArgumentException ex){message(ex.getMessage());}
    }
    private void searchName(){
        List<Product> matches=manager.searchName(name.getText().trim());showRows(matches);
        if(matches.isEmpty())message("No matching products.");
    }
    private void filterCategory(){
        List<Product> matches=manager.byCategory((String)category.getSelectedItem());showRows(matches);
        if(matches.isEmpty())message("No products in this category.");
    }
    public void refreshInventory(){displayAll();}
    private void displayAll(){showRows(manager.all());}
    private void restock(){
        try {
            Product p=manager.find(productId());
            if(p==null){message("Product not found.");return;}
            String answer=JOptionPane.showInputDialog(table,"Quantity to add:");
            if(answer==null)return;
            p.restock(Integer.parseInt(answer.trim())); displayAll(); fill(p);message("Stock updated.");
        } catch(IllegalArgumentException ex){message(ex.getMessage());}
    }
    private void showRows(List<Product> products){
        model.setRowCount(0);
        for(Product p:products)model.addRow(new Object[]{p.id,p.name,p.category,p.farmerId,
            p.price,p.weightKg,p.stock,p.unit,p.minimumOrder,p.description});
    }
    private void fill(Product p){
        id.setText(String.valueOf(p.id));name.setText(p.name);category.setSelectedItem(p.category);
        farmer.setText(p.farmerId);price.setText(String.valueOf(p.price));
        weight.setText(String.valueOf(p.weightKg));stock.setText(String.valueOf(p.stock));
        unit.setText(p.unit);minimum.setText(String.valueOf(p.minimumOrder));
        description.setText(p.description==null?"":p.description);
    }
    private void clearFields(){
        id.setText("");name.setText("");farmer.setText("");price.setText("");
        weight.setText("");stock.setText("");unit.setText("kg");minimum.setText("1");
        description.setText("");category.setSelectedIndex(0);table.clearSelection();
    }
}
