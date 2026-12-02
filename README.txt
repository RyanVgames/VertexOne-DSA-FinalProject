AgriLink — IntelliJ IDEA project
1. Extract the ZIP. Open the AgriLink folder using File > Open in IntelliJ IDEA.
2. Select a Project SDK (JDK 11 or 17 or newer) under File > Project Structure > Project.
3. Select AgriLink in the run configuration dropdown and click Run. Alternatively open Main.java and run its main method.
No external dependencies. The project root is the source root; the PNG logo is copied as a resource.
Optional: build scripts create a JAR for use outside IntelliJ.

All Java source and test files are in the AgriLink folder, in the default package.
Build scripts compile them together and embed the original logo in the JAR.
Tests: after building, run java -cp build ShoppingCartTest (or AVLTest, IntegrationTest, ReportsTest, NavigationTest, ThemeTest, SecurityTest). GUI tests need a graphical display.
Data remains in memory; payments are recorded only; checkout uses whole kilograms.

Crop Catalog security: click Admin login on the Crop Catalog page. First use creates a local administrator password (minimum 12 characters); username is admin. Subsequent logins use that password. Log out to lock listing edits. Browsing remains available. Credentials are salted PBKDF2 hashes in Java Preferences. This is local catalog UI protection only, not application-wide access control; Product Management remains accessible.
Settings > Security management shares the Crop Catalog administrator session. First use requires a password of at least 12 characters.
Account & Settings Edition: sign in via Settings, then Change username / password. Leave new password blank to change username only. Credential changes require the current password and sign out the session. Five failed attempts trigger a one-minute session-local lockout. Catalog management authorization expires after five minutes without protected management activity. Low-stock threshold is saved locally. This is not server-side or application-wide security.

Startup authentication: Main opens LoginGUI before creating the dashboard. First launch sets a password for admin; existing installations use their existing catalog credentials. Settings changes apply to future startup logins. Catalog editing still requires its own administrator unlock. This is local desktop access control, not a server-side security boundary. Restarting resets the failed-attempt lockout.

Buyer registration: after initial administrator setup, choose Create buyer account on the startup login screen. Usernames are case-insensitive for buyers and passwords require 12 characters. Buyer accounts are stored locally with salted PBKDF2 hashes. Buyers can access Home, Buyer Marketplace and appearance settings; management, reports and administrator settings remain administrator-only. Orders and products remain session-only. Exit and reopen to switch accounts. Buyer credential changes are not implemented; existing administrator credential changes remain available.
