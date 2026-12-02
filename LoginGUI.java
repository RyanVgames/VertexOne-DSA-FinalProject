import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.prefs.Preferences;

final class LoginGUI {
 static void launch(java.util.function.Consumer<User> authenticated) {
  Theme.install();
  CatalogSecurity security=new CatalogSecurity(Preferences.userRoot().node("agrilink/catalog-security"));
  BuyerAccounts buyers=new BuyerAccounts(Preferences.userRoot().node("agrilink/buyers"),security);
  int[] failures={0}; long[] blocked={0};
  JFrame frame=new JFrame("AgriLink | Secure access");
  frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
  JPanel panel=new JPanel(); panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));
  panel.setBorder(BorderFactory.createEmptyBorder(24,36,24,36));
  java.net.URL resource=LoginGUI.class.getResource("/agrilink-logo.png");
  JLabel logo=new JLabel("AgriLink"); logo.setAlignmentX(Component.CENTER_ALIGNMENT);
  if(resource!=null){ImageIcon image=new ImageIcon(resource); int w=250; int h=Math.max(1,image.getIconHeight()*w/image.getIconWidth()); logo.setText("");logo.setIcon(new ImageIcon(image.getImage().getScaledInstance(w,h,Image.SCALE_SMOOTH)));frame.setIconImage(image.getImage());}
  panel.add(logo); panel.add(Box.createVerticalStrut(14));
  boolean setup=!security.configured();
  JLabel title=new JLabel(setup?"Create administrator password":"Welcome back");title.setFont(new Font("SansSerif",Font.BOLD,24));title.setAlignmentX(Component.CENTER_ALIGNMENT);panel.add(title);
  JLabel hint=new JLabel(setup?"First use: choose at least 12 characters.":"Sign in to access AgriLink.");hint.setAlignmentX(Component.CENTER_ALIGNMENT);panel.add(hint);panel.add(Box.createVerticalStrut(18));
  JTextField user=new JTextField(setup?security.username():"",24);user.setEditable(!setup);
  JPasswordField password=new JPasswordField(24), confirm=new JPasswordField(24);
  JPanel fields=new JPanel(new GridLayout(0,1,0,6));fields.add(new JLabel("Username"));fields.add(user);fields.add(new JLabel("Password"));fields.add(password);if(setup){fields.add(new JLabel("Confirm password"));fields.add(confirm);}panel.add(fields);
  JCheckBox show=new JCheckBox("Show password");char echo=password.getEchoChar();show.addActionListener(e->{password.setEchoChar(show.isSelected()?(char)0:echo);confirm.setEchoChar(show.isSelected()?(char)0:echo);});panel.add(show);
  JLabel status=new JLabel(" ");status.setAlignmentX(Component.CENTER_ALIGNMENT);panel.add(status);
  JButton enter=new JButton(setup?"Create account and sign in":"Sign in");enter.setAlignmentX(Component.CENTER_ALIGNMENT);panel.add(enter);
  enter.addActionListener(e->{char[] secret=password.getPassword(), repeated=confirm.getPassword();try{
   if(System.currentTimeMillis()<blocked[0] || security.blocked()){status.setText("Too many attempts. Try again in 60 seconds.");return;}
   if(setup){if(!Arrays.equals(secret,repeated)){status.setText("Passwords do not match.");return;}security.setup(secret);}
   String name=user.getText().trim(); User account=null;
   if(name.equals(security.username())){if(security.login(name,secret))account=new User("B001",name,Role.ADMIN,"");}
   else account=buyers.login(name,secret);
   if(account==null){if(++failures[0]>=5){blocked[0]=System.currentTimeMillis()+60000;failures[0]=0;}status.setText(System.currentTimeMillis()<blocked[0]||security.blocked()?"Too many attempts. Try again in 60 seconds.":"Incorrect username or password.");return;}
   security.logout();frame.dispose();authenticated.accept(account);
  }catch(IllegalArgumentException|IllegalStateException ex){status.setText(ex.getMessage());}finally{Arrays.fill(secret,'\0');Arrays.fill(repeated,'\0');password.setText("");confirm.setText("");}});
  if(!setup){JButton signup=new JButton("Create buyer account");signup.setAlignmentX(Component.CENTER_ALIGNMENT);panel.add(Box.createVerticalStrut(8));panel.add(signup);signup.addActionListener(e->{
   JTextField name=new JTextField(24);JPasswordField pass=new JPasswordField(24), again=new JPasswordField(24);JPanel form=new JPanel(new GridLayout(0,1,0,6));form.add(new JLabel("Username"));form.add(name);form.add(new JLabel("Password (12+ characters)"));form.add(pass);form.add(new JLabel("Confirm password"));form.add(again);Theme.polish(form);
   while(JOptionPane.showConfirmDialog(frame,form,"Create buyer account",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){char[] a=pass.getPassword(),b=again.getPassword();try{if(!Arrays.equals(a,b))throw new IllegalArgumentException("Passwords do not match.");buyers.register(name.getText().trim(),a);user.setText(name.getText().trim());status.setText("Account created. Sign in to continue.");break;}catch(RuntimeException ex){JOptionPane.showMessageDialog(frame,ex.getMessage());}finally{Arrays.fill(a,'\0');Arrays.fill(b,'\0');pass.setText("");again.setText("");}}
  });}
  frame.setContentPane(panel);frame.getRootPane().setDefaultButton(enter);Theme.polish(panel);frame.pack();frame.setMinimumSize(new Dimension(430,frame.getHeight()));frame.setLocationRelativeTo(null);frame.setVisible(true);
 }
}
