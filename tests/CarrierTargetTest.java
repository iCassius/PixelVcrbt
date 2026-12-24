package io.github.icassius.pixelvcrbt;

public final class CarrierTargetTest {
    static int n;
    static void check(boolean b, String name) {
        n++;
        if (!b) throw new AssertionError(name);
    }

    public static void main(String[] args) {
        check(CarrierTarget.matches(2237, "460", "11"), "exact china telecom match");
        check(!CarrierTarget.matches(2238, "460", "11"), "carrierId mismatch");
        check(!CarrierTarget.matches(2237, "461", "11"), "mcc mismatch");
        check(!CarrierTarget.matches(2237, "460", "01"), "mnc mismatch");
        check(!CarrierTarget.matches(2237, null, "11"), "null mcc rejected");
        check(!CarrierTarget.matches(2237, "460", null), "null mnc rejected");
        check("com.google.android.dialer".equals(CarrierTarget.DIALER_PACKAGE), "dialer package constant");
        System.out.println("CarrierTarget: " + n + " assertions passed");
    }
}
