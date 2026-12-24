package io.github.icassius.pixelvcrbt;

/**
 * 集中维护目标运营商与宿主包名常量，避免在多个类之间硬编码重复匹配逻辑。
 */
final class CarrierTarget {
    static final String DIALER_PACKAGE = "com.google.android.dialer";
    static final int CHINA_TELECOM_CARRIER_ID = 2237;
    static final String MCC_CHINA = "460";
    static final String MNC_CHINA_TELECOM = "11";

    private CarrierTarget() {}

    /**
     * 判断给定订阅的运营商标识是否匹配当前支持的目标运营商（中国电信 460/11, carrierId=2237）。
     */
    static boolean matches(int carrierId, String mcc, String mnc) {
        return carrierId == CHINA_TELECOM_CARRIER_ID
                && MCC_CHINA.equals(mcc)
                && MNC_CHINA_TELECOM.equals(mnc);
    }
}
