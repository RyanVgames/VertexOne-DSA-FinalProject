import java.security.*;
import java.util.*;
import java.util.prefs.Preferences;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
final class CatalogSecurity {
 private final Preferences prefs;
 private boolean signedIn;
 private int failures; private long blockedUntil, lastActivity;
 String username(){return prefs.get("username","admin");}
 boolean blocked(){return System.currentTimeMillis()<blockedUntil;}
 void touch(){lastActivity=System.currentTimeMillis();}
 void change(String name,char[] current,char[] next){if(!signedIn()||!login(username(),current))throw new IllegalArgumentException("Current password incorrect or account locked."); if(!name.matches("[A-Za-z0-9_.-]{3,32}"))throw new IllegalArgumentException("Username must be 3–32 letters, numbers, dots, underscores or hyphens."); if(!name.equalsIgnoreCase(username()) && new BuyerAccounts(Preferences.userRoot().node("agrilink/buyers"),this).exists(name))throw new IllegalArgumentException("Username is already taken."); if(next.length>0)savePassword(next);prefs.put("username",name);logout();}

 CatalogSecurity(Preferences prefs){this.prefs=prefs;}
 boolean configured(){return prefs.get("hash",null)!=null;}
 boolean signedIn(){if(signedIn && System.currentTimeMillis()-lastActivity>=300000)logout();return signedIn;}
 void logout(){signedIn=false;}
 void setup(char[] password){if(configured())throw new IllegalStateException("Already configured");savePassword(password);}
 private void savePassword(char[] password){if(password.length<12)throw new IllegalArgumentException("Use at least 12 characters.");byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);prefs.put("salt",Base64.getEncoder().encodeToString(salt));prefs.put("hash",Base64.getEncoder().encodeToString(hash(password,salt)));try{prefs.flush();}catch(Exception e){throw new IllegalStateException("Could not save credentials",e);}}
 boolean login(String username,char[] password){signedIn=false;if(blocked()||!configured())return false;byte[] salt=Base64.getDecoder().decode(prefs.get("salt",""));boolean match=MessageDigest.isEqual(hash(password,salt),Base64.getDecoder().decode(prefs.get("hash","")));signedIn=match&&username().equals(username);if(signedIn){failures=0;touch();}else if(++failures>=5){blockedUntil=System.currentTimeMillis()+60000;failures=0;}return signedIn;}
 private static byte[] hash(char[] password,byte[] salt){PBEKeySpec spec=new PBEKeySpec(password,salt,600000,256);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}catch(GeneralSecurityException e){throw new IllegalStateException(e);}finally{spec.clearPassword();}}
}
