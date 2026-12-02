import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.Locale;

final class Reports extends JPanel {
 private final ProductManager products; private final OrderManager orders;
 private final JLabel summary=new JLabel(), thresholdLabel=new JLabel();
 static final java.util.prefs.Preferences PREFS=java.util.prefs.Preferences.userRoot().node("agrilink/report-settings");
 static int threshold(){return PREFS.getInt("lowStock",10); }
 private final DefaultTableModel stock=model("ID","Product","Category","Stock","Unit","Status"), sales=model("Order","Buyer","Status","Payment","Total (PHP)");
 private final JTabbedPane tabs=new JTabbedPane();
 static DefaultTableModel model(String... columns){return new DefaultTableModel(columns,0){public boolean isCellEditable(int r,int c){return false;}};}
 Reports(ProductManager p,OrderManager o){super(new BorderLayout(0,16));products=p;orders=o;setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
 JPanel top=new JPanel(new GridLayout(0,1,0,8)); JLabel title=new JLabel("Inventory & sales reports");title.setFont(new Font("SansSerif",Font.BOLD,28));top.add(title);top.add(summary);top.add(thresholdLabel);add(top,BorderLayout.NORTH);
 tabs.addTab("Stock alerts",new JScrollPane(new JTable(stock)));tabs.addTab("Order report",new JScrollPane(new JTable(sales)));add(tabs,BorderLayout.CENTER);
 JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton refresh=new JButton("Refresh"),export=new JButton("Export current report (CSV)");refresh.addActionListener(e->refresh());export.addActionListener(e->export());actions.add(refresh);actions.add(export);add(actions,BorderLayout.SOUTH);refresh();}
 static String status(Product p){return p.stock==0?"Out of stock":p.stock<=threshold()||p.stock<p.minimumOrder?"Low stock":"Available";}
 static double deliveredTotal(java.util.List<Order> orders){return orders.stream().filter(o->o.status==OrderStatus.DELIVERED).mapToDouble(Order::total).sum();}
 void refresh(){thresholdLabel.setText("Low stock: "+threshold()+" units or fewer, or below minimum order.");stock.setRowCount(0);sales.setRowCount(0);int alerts=0;for(Product p:products.all()){String s=status(p);if(!s.equals("Available"))alerts++;stock.addRow(new Object[]{p.id,p.name,p.category,p.stock,p.unit,s});}for(Order o:orders.all())sales.addRow(new Object[]{o.id,o.buyerId,o.status,o.paymentStatus,String.format(Locale.ROOT,"%.2f",o.total())});summary.setText(String.format(Locale.ROOT,"%d stock alerts  |  %d orders  |  Delivered order value: PHP %,.2f",alerts,orders.all().size(),deliveredTotal(orders.all())));}
 static String cell(Object value){String s=String.valueOf(value);if(s.matches("(?s)^[\\s]*[=+@-].*"))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
 static String csv(DefaultTableModel m){StringBuilder b=new StringBuilder();for(int r=-1;r<m.getRowCount();r++){for(int c=0;c<m.getColumnCount();c++){if(c>0)b.append(',');b.append(cell(r<0?m.getColumnName(c):m.getValueAt(r,c)));}b.append("\r\n");}return b.toString();}
 private void export(){refresh();JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new java.io.File(tabs.getSelectedIndex()==0?"inventory.csv":"orders.csv"));if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;Path path=chooser.getSelectedFile().toPath();if(!path.toString().toLowerCase(Locale.ROOT).endsWith(".csv"))path=Paths.get(path.toString()+".csv");if(Files.exists(path)&&JOptionPane.showConfirmDialog(this,"Replace existing file?","Export",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{Files.writeString(path,csv(tabs.getSelectedIndex()==0?stock:sales),StandardCharsets.UTF_8);JOptionPane.showMessageDialog(this,"Report exported.");}catch(IOException ex){JOptionPane.showMessageDialog(this,"Export failed: "+ex.getMessage());}}
}
