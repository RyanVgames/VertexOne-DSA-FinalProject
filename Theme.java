import javax.swing.*;import javax.swing.plaf.*;import javax.swing.text.JTextComponent;import javax.swing.border.*;import java.awt.*;
public final class Theme {
 static final Color GREEN=new Color(26,74,53), PAPER=new Color(245,248,245), INK=new Color(30,49,39);
 static boolean dark;
 static final java.util.prefs.Preferences PREF=java.util.prefs.Preferences.userNodeForPackage(Theme.class);
 static Color foreground(){return dark?new Color(232,240,234):INK;}
 static Color background(){return dark?new Color(28,34,31):PAPER;}
 static Color surface(){return dark?new Color(40,49,44):Color.WHITE;}
 static final Color SELECT=new Color(52,111,76);
 public static void install(){apply(PREF.getBoolean("darkMode",false));}
 static void apply(boolean value){
  dark=value;
  try{for(UIManager.LookAndFeelInfo i:UIManager.getInstalledLookAndFeels())if(i.getName().equals("Nimbus")){UIManager.setLookAndFeel(i.getClassName());break;}}catch(Exception ignored){}
  Color bg=background(), surface=surface(), fg=foreground(), muted=dark?new Color(165,180,170):new Color(90,105,95);
  UIManager.put("control",bg); UIManager.put("nimbusBase",dark?new Color(45,75,59):GREEN); UIManager.put("nimbusLightBackground",surface); UIManager.put("nimbusBlueGrey",dark?new Color(58,70,63):new Color(169,185,176)); UIManager.put("nimbusSelectionBackground",SELECT); UIManager.put("nimbusSelectedText",Color.WHITE); UIManager.put("text",fg); UIManager.put("textForeground",fg); UIManager.put("nimbusDisabledText",muted); UIManager.put("defaultFont",new FontUIResource("SansSerif",Font.PLAIN,14)); UIManager.put("Table.alternateRowColor",dark?new Color(35,43,38):new Color(235,243,237));
  for(String key:new String[]{"Label","Button","ToggleButton","CheckBox","RadioButton","TextField","FormattedTextField","PasswordField","TextArea","TextPane","EditorPane","ComboBox","Table","TableHeader","TabbedPane","OptionPane","TitledBorder","List","Tree","Menu","MenuItem","PopupMenu","ToolTip","Spinner"}){
   UIManager.put(key+".foreground",fg); UIManager.put(key+".textForeground",fg); UIManager.put(key+"[Enabled].textForeground",fg); UIManager.put(key+"[Disabled].textForeground",muted); UIManager.put(key+".disabledText",muted); UIManager.put(key+".selectionForeground",Color.WHITE); UIManager.put(key+".selectionBackground",SELECT);
   for(String state:new String[]{"Focused","MouseOver","Pressed","Selected","Focused+Selected","Enabled+Selected","Focused+MouseOver","Focused+Pressed"})UIManager.put(key+"["+state+"].textForeground",fg);
  }
  UIManager.put("Table[Enabled+Selected].textForeground",Color.WHITE);UIManager.put("List[Selected].textForeground",Color.WHITE);UIManager.put("ComboBox:\"ComboBox.listRenderer\"[Selected].textForeground",Color.WHITE);UIManager.put("TitledBorder.titleColor",fg);UIManager.put("OptionPane.messageForeground",fg);
  for(String key:new String[]{"TextField","FormattedTextField","PasswordField","TextArea","TextPane","EditorPane","Table","List","ComboBox","Tree"}){UIManager.put(key+".background",surface);UIManager.put(key+".caretForeground",fg);}
 }
 static void change(JFrame frame,boolean value){apply(value);PREF.putBoolean("darkMode",value);for(Window w:Window.getWindows())if(w.isDisplayable()){SwingUtilities.updateComponentTreeUI(w);polish(w);w.revalidate();w.repaint();}}
 static JButton nav(String text){JButton b=new JButton(text);b.setForeground(Color.WHITE);b.setBackground(new Color(43,91,68));b.putClientProperty("agrilink.brand",true);b.setOpaque(true);b.setContentAreaFilled(false);b.setBorder(BorderFactory.createEmptyBorder(12,10,12,10));b.setHorizontalAlignment(SwingConstants.LEFT);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,48));return b;}
 static void borderColors(Border b){if(b instanceof TitledBorder){((TitledBorder)b).setTitleColor(foreground());borderColors(((TitledBorder)b).getBorder());}else if(b instanceof CompoundBorder){borderColors(((CompoundBorder)b).getInsideBorder());borderColors(((CompoundBorder)b).getOutsideBorder());}}
 static void polish(Component c){
  boolean brand=c instanceof JComponent && Boolean.TRUE.equals(((JComponent)c).getClientProperty("agrilink.brand"));
  if(!brand && (c instanceof JLabel||c instanceof AbstractButton||c instanceof JTextComponent||c instanceof JComboBox||c instanceof JTable||c instanceof JList||c instanceof JTabbedPane||c instanceof javax.swing.table.JTableHeader))c.setForeground(foreground());
  if(c instanceof JTextComponent){JTextComponent t=(JTextComponent)c;t.setBackground(surface());t.setCaretColor(foreground());t.setSelectionColor(SELECT);t.setSelectedTextColor(Color.WHITE);t.setDisabledTextColor(dark?new Color(165,180,170):new Color(90,105,95));}
  if(c instanceof JTable){JTable t=(JTable)c;t.setBackground(surface());t.setSelectionBackground(SELECT);t.setSelectionForeground(Color.WHITE);t.setRowHeight(34);t.setShowGrid(false);t.setIntercellSpacing(new Dimension(0,1));t.getTableHeader().setPreferredSize(new Dimension(0,36));t.getTableHeader().setFont(new Font("SansSerif",1,13));t.getTableHeader().setForeground(foreground());}
  if(c instanceof JList){JList<?> l=(JList<?>)c;l.setBackground(surface());l.setSelectionBackground(SELECT);l.setSelectionForeground(Color.WHITE);}
  if(c instanceof JComponent)borderColors(((JComponent)c).getBorder());
  if(c instanceof JButton)c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
  if(c instanceof Container)for(Component child:((Container)c).getComponents())polish(child);
 }
}
