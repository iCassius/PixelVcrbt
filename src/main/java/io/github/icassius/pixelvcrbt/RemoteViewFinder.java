package io.github.icassius.pixelvcrbt;

import android.content.Context;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 无状态的远端视频视图遍历与查找辅助类。
 * 将依赖 Google Dialer 视图树结构与资源 ID 的逻辑从 PixelVcrbtBridge.Session 中隔离出来。
 */
final class RemoteViewFinder {
    private static final String REMOTE_ANCHOR_ID = "videocall_video_remote";

    private RemoteViewFinder() {}

    /**
     * 在根节点下定位唯一的远端有效视频视图（TextureView 或 SurfaceView），
     * 并排除自建 fallback panel 以及预览/本地摄像头视图。
     */
    static View findRemote(View root, View excludedPanel, String hostPackage, float minimumArea) {
        int id = root.getResources().getIdentifier(REMOTE_ANCHOR_ID, "id", hostPackage);
        View anchor = id == 0 ? null : root.findViewById(id);
        if (anchor == null) return null;
        List<View> candidates = new ArrayList<>();
        collectRemote(anchor, excludedPanel, minimumArea, candidates);
        return candidates.size() == 1 ? candidates.get(0) : null;
    }

    private static void collectRemote(View view, View excludedPanel, float minimumArea, List<View> candidates) {
        if (view == excludedPanel || !view.isShown() || !view.isAttachedToWindow()) return;
        String name = "";
        try {
            if (view.getId() != View.NO_ID) {
                name = view.getResources().getResourceEntryName(view.getId()).toLowerCase(Locale.ROOT);
            }
        } catch (Throwable ignored) {}
        if (name.contains("preview") || name.contains("camera") || name.contains("local")) return;
        if (view.getWidth() * view.getHeight() >= minimumArea) {
            if (view instanceof TextureView && ((TextureView) view).isAvailable() && ((TextureView) view).getSurfaceTexture() != null) {
                candidates.add(view);
            }
            if (view instanceof SurfaceView && ((SurfaceView) view).getHolder().getSurface().isValid()) {
                candidates.add(view);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int n = 0; n < group.getChildCount(); n++) {
                collectRemote(group.getChildAt(n), excludedPanel, minimumArea, candidates);
            }
        }
    }

    /**
     * 检查视图树中是否存在面积达到阈值的原生 TextureView/SurfaceView（排除自建 panel）。
     */
    static boolean hasLargeSurface(View view, View excludedPanel, float minimumArea) {
        if (view == excludedPanel || !view.isShown() || !view.isAttachedToWindow()) return false;
        if ((view instanceof TextureView || view instanceof SurfaceView) && view.getWidth() * view.getHeight() >= minimumArea) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int n = 0; n < group.getChildCount(); n++) {
                if (hasLargeSurface(group.getChildAt(n), excludedPanel, minimumArea)) return true;
            }
        }
        return false;
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
