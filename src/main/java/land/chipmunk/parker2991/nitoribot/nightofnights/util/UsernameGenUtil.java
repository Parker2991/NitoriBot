package land.chipmunk.parker2991.nitoribot.nightofnights.util;

public class UsernameGenUtil {
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public static String generateUsername () {
        String username = "";

        for (
            int i = 0;
            i < 3 + Math.floor(Math.random() * 14);
            i++
        ) {
            final int randomIndex = (int) Math.floor(Math.random() * CHARACTERS.length());

            username += CHARACTERS.toCharArray()[randomIndex];
        }
        return username;
    }
}