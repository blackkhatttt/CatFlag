package com.fastflag.windows;

/** Desktop-only system information bridge. */
public final class DesktopServices {
    private DesktopServices() {}

    public static String operatingSystemName() {
        return System.getProperty("os.name", "Unknown");
    }

    public static int availableProcessors() {
        return Runtime.getRuntime().availableProcessors();
    }
}
