import java.util.prefs.Preferences;
public class SecurityTest {
 public static void main(String[] args) throws Exception {
 Preferences p=Preferences.userRoot().node("agrilink-test-"+System.nanoTime());
 try {CatalogSecurity s=new CatalogSecurity(p);char[] a="original-password".toCharArray(),b="replacement-password".toCharArray();s.setup(a);if(!s.login("admin",a))throw new AssertionError();s.change("farmer.admin",a,b);if(s.signedIn()||!new CatalogSecurity(p).login("farmer.admin",b))throw new AssertionError();for(int i=0;i<5;i++)if(s.login("admin",a))throw new AssertionError();if(!s.blocked()||s.login("farmer.admin",b))throw new AssertionError();System.out.println("PASS credentials, persistence, logout, lockout");}finally{p.removeNode();}
 }
}
