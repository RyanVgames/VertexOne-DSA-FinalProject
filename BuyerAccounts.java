import java.util.Locale;
import java.util.prefs.Preferences;
final class BuyerAccounts {
 private final Preferences root; private final CatalogSecurity admin;
 BuyerAccounts(Preferences root,CatalogSecurity admin){this.root=root;this.admin=admin;}
 static String key(String name){return name.toLowerCase(Locale.ROOT);}
 boolean exists(String name){if(!name.matches("[A-Za-z0-9_.-]{3,32}"))return false;try{return root.nodeExists(key(name)) && root.node(key(name)).get("hash",null)!=null;}catch(Exception e){throw new IllegalStateException("Cannot read accounts",e);}}
 void register(String name,char[] password){if(!name.matches("[A-Za-z0-9_.-]{3,32}"))throw new IllegalArgumentException("Username must be 3–32 letters, numbers, dots, underscores or hyphens.");if(name.equalsIgnoreCase(admin.username())||name.equalsIgnoreCase("admin")||exists(name))throw new IllegalArgumentException("Username is already taken.");new CatalogSecurity(root.node(key(name))).setup(password);}
 User login(String name,char[] password){if(!name.matches("[A-Za-z0-9_.-]{3,32}")||!exists(name))return null;String k=key(name);return new CatalogSecurity(root.node(k)).login("admin",password)?new User("buyer:"+k,k,Role.BUYER,""):null;}
}
