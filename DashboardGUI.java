import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
final class DashboardGUI {
 static void launch(){launch(new User("B001","admin",Role.ADMIN,""));}
 static void launch(User account){
  boolean admin=account.role==Role.ADMIN;
  Theme.install(); ProductManager products=new ProductManager();
  Product rice=new Product(101,"Rice","Grains",50,1,100,"F001"); rice.description="Freshly harvested rice"; products.add(rice);
  Product mango=new Product(102,"Mango","Fruits",120,1,50,"F002"); mango.description="Fresh mangoes"; products.add(mango);
  OrderManager orders=new OrderManager(products); User buyer=new User(account.id,account.username,Role.BUYER,"");
  AgriculturalProductGUI inventory=new AgriculturalProductGUI(products); BuyerShoppingGUI shop=new BuyerShoppingGUI(products,orders,buyer); TempGUI market=new TempGUI(products);
  JFrame frame=new JFrame("AgriLink | Agricultural Marketplace"); frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
  JPanel root=new JPanel(new BorderLayout()); frame.setContentPane(root);
  JPanel sidebar=new JPanel(); sidebar.setLayout(new BoxLayout(sidebar,BoxLayout.Y_AXIS)); sidebar.setBackground(Theme.GREEN); sidebar.setBorder(BorderFactory.createEmptyBorder(26,16,20,16)); sidebar.setPreferredSize(new Dimension(218,0));
  java.net.URL logoResource=DashboardGUI.class.getResource("/agrilink-logo.png");
  if(logoResource==null){java.io.File logoFile=new java.io.File("agrilink-logo.png");if(logoFile.isFile())try{logoResource=logoFile.toURI().toURL();}catch(java.net.MalformedURLException ignored){}}
  ImageIcon logo=logoResource==null?null:new ImageIcon(logoResource);
  JLabel brand=new JLabel("AgriLink"); brand.setFont(new Font("SansSerif",Font.BOLD,30)); brand.putClientProperty("agrilink.brand",true); brand.setForeground(Color.WHITE);
  if(logo!=null && logo.getIconWidth()>0){brand.setText("");brand.setIcon(new ImageIcon(logo.getImage().getScaledInstance(186,124,Image.SCALE_SMOOTH)));frame.setIconImage(logo.getImage());}
  brand.setAlignmentX(Component.LEFT_ALIGNMENT);sidebar.add(brand); JLabel tag=new JLabel("AGRICULTURAL MARKET"); tag.putClientProperty("agrilink.brand",true); tag.setForeground(new Color(195,221,203)); tag.setFont(new Font("SansSerif",0,11)); sidebar.add(tag); sidebar.add(Box.createVerticalStrut(24)); root.add(sidebar,BorderLayout.WEST);
  CardLayout cards=new CardLayout(); JPanel pages=new JPanel(cards); root.add(pages,BorderLayout.CENTER);
  JPanel dashboard=new JPanel(new BorderLayout(0,24)); dashboard.setBorder(BorderFactory.createEmptyBorder(36,32,32,32));
  JPanel intro=new JPanel(new GridLayout(0,1,0,8)); JLabel title=new JLabel("Welcome to AgriLink"); title.setFont(new Font("SansSerif",1,30)); intro.add(title);intro.add(new JLabel("Signed in as "+account.username+" | "+account.role)); intro.add(new JLabel("Manage your harvest, browse products and track your orders.")); JLabel stats=new JLabel(); stats.setFont(new Font("SansSerif",1,18)); intro.add(stats); dashboard.add(intro,BorderLayout.NORTH);
  JPanel tiles=new JPanel(new GridLayout(3,1,0,14)); dashboard.add(tiles,BorderLayout.CENTER); pages.add(dashboard,"Home");
  String[] names={"Home","Product Management","Buyer Marketplace","Crop Catalog"}; Runnable[] refresh={()->stats.setText(products.all().size()+" products in inventory  |  "+orders.ordersFor(buyer.id).size()+" buyer orders"),inventory::refreshInventory,shop::refresh,market::refreshCatalog};
  JFrame[] windows={inventory,shop,market}; for(int i=0;i<3;i++){Container content=windows[i].getContentPane(); windows[i].setContentPane(new JPanel()); JPanel page=new JPanel(new BorderLayout(0,12)); page.setBorder(BorderFactory.createEmptyBorder(16,18,18,18)); JPanel bar=new JPanel(new BorderLayout()); JButton back=new JButton("Back to Home"); back.addActionListener(e->{refresh[0].run();cards.show(pages,"Home");}); bar.add(back,BorderLayout.WEST); page.add(bar,BorderLayout.NORTH); page.add(content,BorderLayout.CENTER); pages.add(page,names[i+1]); windows[i].dispose(); }
  String[] descriptions={"Manage products, prices and stock","Browse products, shopping cart and orders","Search and manage AVL crop listings"};
  for(int i=0;i<names.length;i++){if(!admin && (i==1||i==3))continue; final int n=i; Runnable go=()->{refresh[n].run();cards.show(pages,names[n]);}; JButton nav=Theme.nav(names[i]); nav.addActionListener(e->go.run()); sidebar.add(nav); sidebar.add(Box.createVerticalStrut(8)); if(i>0){JButton tile=new JButton("<html><b style='font-size:16px'>"+names[i]+"</b><br>"+descriptions[i-1]+"</html>"); tile.setHorizontalAlignment(SwingConstants.LEFT); tile.addActionListener(e->go.run()); tiles.add(tile);}}
  Reports reports=new Reports(products,orders); pages.add(reports,"Reports"); JButton reportNav=Theme.nav("Reports & stock alerts");reportNav.addActionListener(e->{reports.refresh();cards.show(pages,"Reports");});if(admin){sidebar.add(reportNav);sidebar.add(Box.createVerticalStrut(8));}
  pages.add(SettingsGUI.create(frame,market,admin),"Settings");
  JButton settingsNav=Theme.nav("Settings");settingsNav.addActionListener(e->cards.show(pages,"Settings"));sidebar.add(settingsNav);
  sidebar.add(Box.createVerticalGlue()); Runnable exit=()->{if(JOptionPane.showConfirmDialog(frame,"Exit AgriLink? Unsaved session data will be lost.","Exit AgriLink",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)System.exit(0);}; JButton quit=Theme.nav("Exit application"); quit.addActionListener(e->exit.run()); sidebar.add(quit); frame.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){exit.run();}});
  Theme.polish(root); refresh[0].run(); frame.setMinimumSize(new Dimension(950,650)); Dimension screen=Toolkit.getDefaultToolkit().getScreenSize(); frame.setSize(Math.min(1450,screen.width-60),Math.min(850,screen.height-80)); frame.setLocationRelativeTo(null); frame.setVisible(true);
 }
}
