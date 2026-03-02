package session;

public class Session {
    public static String userId;
    public static String username;
    public static String role;

    // student info (if role STUDENT)
    public static String studentId;
    
    public static String lastError;

    public static void clear() {
        userId = null;
        username = null;
        role = null;
        studentId = null;
        lastError = null;
    }
}