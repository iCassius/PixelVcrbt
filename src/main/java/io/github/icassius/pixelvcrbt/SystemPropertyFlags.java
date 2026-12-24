package io.github.icassius.pixelvcrbt;

import java.lang.reflect.Method;

/**
 * 统一封装 android.os.SystemProperties 读取与开关解析。
 * 通过静态 volatile 缓存反射 Method，避免高频路径（如通话期间 1s watchdog）重复查找类与方法。
 */
final class SystemPropertyFlags {
    static final String KEY_DISABLED = "persist.sys.vcrbt.disabled";
    static final String KEY_AUDIO_PRESERVE = "persist.sys.vcrbt.audio_preserve";
    static final String KEY_CARRIER_FALLBACK = "persist.sys.vcrbt.carrier_fallback";
    static final String KEY_SIM_STATE = "gsm.sim.state";
    static final String LOCAL_DISABLE_FILE = "vcrbt_disabled";

    @FunctionalInterface
    interface Reader {
        String get(String key, String defaultValue) throws Exception;
    }

    private static volatile Method cachedGet;

    private SystemPropertyFlags() {}

    private static Method resolveGetMethod() throws Exception {
        Method method = cachedGet;
        if (method != null) return method;
        synchronized (SystemPropertyFlags.class) {
            method = cachedGet;
            if (method == null) {
                method = Class.forName("android.os.SystemProperties")
                        .getMethod("get", String.class, String.class);
                cachedGet = method;
            }
            return method;
        }
    }

    /**
     * 通过缓存的反射方法读取系统属性；读取失败时抛出异常以便调用方记录诊断原因。
     */
    static String get(String key, String defaultValue) throws Exception {
        Object value = resolveGetMethod().invoke(null, key, defaultValue);
        return value instanceof String ? (String) value : defaultValue;
    }

    /**
     * 读取布尔开关属性。返回值语义与 {@link SwitchValue#parse(String, boolean)} 一致：
     * {@code null} 表示属性值非法或无法解析。
     */
    static Boolean readSwitch(String key, String defaultValue, boolean inverted) throws Exception {
        return readSwitch(SystemPropertyFlags::get, key, defaultValue, inverted);
    }

    /**
     * 可注入读取器的纯逻辑重载，便于 JVM 单元测试覆盖开关解析与异常传播。
     */
    static Boolean readSwitch(Reader reader, String key, String defaultValue, boolean inverted) throws Exception {
        return SwitchValue.parse(reader.get(key, defaultValue), inverted);
    }

    /**
     * 宽松读取开关属性；仅当属性值严格为 "1" 时返回 true，异常或其它值返回 false。
     */
    static boolean readEnabledOrFalse(String key, String defaultValue) {
        try {
            return "1".equals(get(key, defaultValue));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * 判断指定卡槽在 gsm.sim.state 逗号分隔字符串中是否已处于 LOADED 状态。
     */
    static boolean isSimSlotLoaded(String simStates, int slotIndex) {
        if (simStates == null || slotIndex < 0) return false;
        String[] states = simStates.split(",", -1);
        return slotIndex < states.length && "LOADED".equals(states[slotIndex]);
    }

    /**
     * 读取当前 gsm.sim.state 并判断指定卡槽是否已就绪。
     */
    static boolean isSimSlotLoaded(int slotIndex) throws Exception {
        return isSimSlotLoaded(get(KEY_SIM_STATE, ""), slotIndex);
    }
}
