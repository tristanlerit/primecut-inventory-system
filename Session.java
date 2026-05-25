public class Session {
    public static String currentUser = null;
    public static String role        = null; // "admin" or "user"

    public static boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }
}