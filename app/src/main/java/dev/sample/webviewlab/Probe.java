package dev.sample.webviewlab;

public final class Probe {
    private Probe() {}

    public static String diagnose(boolean visible, int width, int height,
                                  boolean finished, boolean frameReady) {
        if (!visible || width <= 0 || height <= 0) return "Check view visibility and layout.";
        if (!finished) return "Waiting for main document.";
        if (!frameReady) return "Waiting for visual state callback.";
        return "Frame ready. Check visible content separately.";
    }
}
