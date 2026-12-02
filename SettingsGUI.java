import javax.swing.*;
import java.awt.*;
final class SettingsGUI {
 static JPanel create(JFrame frame, TempGUI market, boolean admin){
  JPanel settings=new JPanel(new BorderLayout(0,20)); settings.setBorder(BorderFactory.createEmptyBorder(36,32,32,32));
  JLabel settingsTitle=new JLabel("Settings"); settingsTitle.setFont(new Font("SansSerif",Font.BOLD,30)); settings.add(settingsTitle,BorderLayout.NORTH);
  JPanel appearance=new JPanel(new GridLayout(0,1,0,12)); appearance.setBorder(BorderFactory.createTitledBorder("Appearance"));
  appearance.add(new JLabel("Choose your preferred application theme."));
  JRadioButton light=new JRadioButton("Light mode",!Theme.dark), dark=new JRadioButton("Dark mode",Theme.dark); ButtonGroup modes=new ButtonGroup(); modes.add(light);modes.add(dark); appearance.add(light);appearance.add(dark);appearance.add(new JLabel("Your preference is saved automatically."));
  light.addActionListener(e->Theme.change(frame,false));dark.addActionListener(e->Theme.change(frame,true));
  JPanel security=new JPanel(new GridLayout(0,1,0,12)); security.setBorder(BorderFactory.createTitledBorder("Security management"));
  security.add(new JLabel("Administrator access protects crop catalog changes."));
  JLabel status=new JLabel(); JButton login=new JButton(), change=new JButton("Change username / password");
  Runnable refresh=()->{status.setText(market.isAdminSignedIn()?"Signed in as "+market.adminUsername():market.isAdminConfigured()?"Locked - browsing only":"Administrator password not configured");change.setEnabled(market.isAdminSignedIn());login.setText(market.isAdminSignedIn()?"Log out and lock catalog":market.isAdminConfigured()?"Administrator login":"Set up administrator password");};
  login.addActionListener(e->{market.toggleAdmin();refresh.run();}); security.add(status);security.add(login);security.add(change);change.addActionListener(e->{market.changeCredentials(settings);refresh.run();});security.add(new JLabel("Auto-lock after 5 minutes without catalog management activity."));security.add(new JLabel("Five failed logins trigger a 60-second lockout."));refresh.run(); new Timer(1000,e->{if(settings.isShowing())refresh.run();}).start();
  JPanel settingsBody=new JPanel(new GridLayout(0,1,0,20));settingsBody.add(appearance);if(admin)settingsBody.add(security);JPanel preferences=new JPanel(new GridLayout(0,1,0,8));preferences.setBorder(BorderFactory.createTitledBorder("Inventory preferences"));preferences.add(new JLabel("Low-stock threshold (units)"));JSpinner threshold=new JSpinner(new SpinnerNumberModel(Reports.threshold(),0,10000,1));preferences.add(threshold);threshold.addChangeListener(e->Reports.PREFS.putInt("lowStock",(Integer)threshold.getValue()));if(admin)settingsBody.add(preferences);
  JPanel help=new JPanel(new GridLayout(0,1,0,8));help.setBorder(BorderFactory.createTitledBorder("Help & About"));help.add(new JLabel("AgriLink | Account & Settings Edition"));JButton guide=new JButton("Application guide");guide.addActionListener(e->JOptionPane.showMessageDialog(settings,"Use Home to navigate. Manage products, shop, browse crops and export reports.\nCatalog edits require administrator login. Data is session-only; payments are simulated."));help.add(guide);settingsBody.add(help);settings.add(new JScrollPane(settingsBody),BorderLayout.CENTER);
  settings.addHierarchyListener(e->{if((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED)!=0 && settings.isShowing())refresh.run();});return settings;
 }
}
