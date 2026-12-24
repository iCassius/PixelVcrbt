package io.github.icassius.pixelvcrbt;

public final class SystemPropertyFlagsTest {
    static int n;
    static void check(boolean b, String name) {
        n++;
        if (!b) throw new AssertionError(name);
    }

    public static void main(String[] args) throws Exception {
        check(Boolean.TRUE.equals(SystemPropertyFlags.readSwitch((k, d) -> "1", "k", "0", false)), "normal 1 enables");
        check(Boolean.FALSE.equals(SystemPropertyFlags.readSwitch((k, d) -> "0", "k", "1", false)), "normal 0 disables");
        check(Boolean.TRUE.equals(SystemPropertyFlags.readSwitch((k, d) -> "0", "k", "1", true)), "inverted 0 enables");
        check(Boolean.FALSE.equals(SystemPropertyFlags.readSwitch((k, d) -> "1", "k", "0", true)), "inverted 1 disables");
        check(SystemPropertyFlags.readSwitch((k, d) -> "true", "k", "0", false) == null, "invalid string returns null");
        check(SystemPropertyFlags.readSwitch((k, d) -> "", "k", "0", false) == null, "empty string returns null");
        check(SystemPropertyFlags.readSwitch((k, d) -> null, "k", "0", false) == null, "null string returns null");
        check(Boolean.TRUE.equals(SystemPropertyFlags.readSwitch((k, d) -> d, "k", "1", false)), "default value forwarded");

        boolean threw = false;
        try {
            SystemPropertyFlags.readSwitch((k, d) -> { throw new SecurityException("denied"); }, "k", "0", false);
        } catch (SecurityException expected) {
            threw = true;
        }
        check(threw, "reader exception propagated");

        check(SystemPropertyFlags.isSimSlotLoaded("LOADED", 0), "single sim loaded");
        check(!SystemPropertyFlags.isSimSlotLoaded("ABSENT", 0), "single sim absent");
        check(SystemPropertyFlags.isSimSlotLoaded("ABSENT,LOADED", 1), "dual sim second slot loaded");
        check(!SystemPropertyFlags.isSimSlotLoaded("ABSENT,LOADED", 0), "dual sim first slot absent");
        check(!SystemPropertyFlags.isSimSlotLoaded("LOADED", 1), "out of range slot returns false");
        check(!SystemPropertyFlags.isSimSlotLoaded("LOADED", -1), "negative slot returns false");
        check(!SystemPropertyFlags.isSimSlotLoaded(null, 0), "null sim state returns false");
        check(!SystemPropertyFlags.isSimSlotLoaded("", 0), "empty sim state returns false");

        System.out.println("SystemPropertyFlags: " + n + " assertions passed");
    }
}
