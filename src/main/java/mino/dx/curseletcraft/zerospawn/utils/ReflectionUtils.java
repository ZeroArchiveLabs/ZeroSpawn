package mino.dx.curseletcraft.zerospawn.utils;

public final class ReflectionUtils {
    private ReflectionUtils() {}

    public static boolean hasClass(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
