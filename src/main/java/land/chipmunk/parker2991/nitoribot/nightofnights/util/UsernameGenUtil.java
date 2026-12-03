package land.chipmunk.parker2991.nitoribot.nightofnights.util;

public final class UsernameGenUtil {
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private UsernameGenUtil () {
    }

    public static String generateUsername () {
        StringBuilder username = new StringBuilder();
        for (int i = 0; i < 3 + Math.floor(Math.random() * 14); i++) {
            final int randomIndex = (int) Math.floor(Math.random() * CHARACTERS.length());
            username.append(CHARACTERS.toCharArray()[randomIndex]);
        }
        return username.toString();
    }
}