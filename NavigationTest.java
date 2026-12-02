import javax.swing.*;import java.awt.*;
public class NavigationTest {
 static JButton find(Container c,String text){for(Component x:c.getComponents()){if(x instanceof JButton && ((JButton)x).getText().equals(text))return (JButton)x;if(x instanceof Container){JButton b=find((Container)x,text);if(b!=null)return b;}}return null;}
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(()->{DashboardGUI.launch(); JFrame f=null;for(Frame x:Frame.getFrames())if(x.isVisible()&&x instanceof JFrame)f=(JFrame)x;if(f==null)throw new AssertionError();for(String name:new String[]{"Product Management","Buyer Marketplace","Crop Catalog","Home"}){JButton b=find(f,name);if(b==null)throw new AssertionError(name);b.doClick();}f.dispose();System.out.println("PASS: sidebar navigation");});System.exit(0);}
}
