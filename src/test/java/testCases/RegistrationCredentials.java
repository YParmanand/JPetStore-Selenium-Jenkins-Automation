package testCases;

public class RegistrationCredentials {

    private static String username;
    private static String password;

    private RegistrationCredentials() {
    }

    public static void setCredentials(String user, String pass) {
        username = user;
        password = pass;
    }

    public static String getUsername() {
        return username;
    }

    public static String getPassword() {
        return password;
    }

    public static boolean areCredentialsAvailable() {
        return username != null
                && !username.isBlank()
                && password != null
                && !password.isBlank();
    }

    public static void clearCredentials() {
        username = null;
        password = null;
    }
}
