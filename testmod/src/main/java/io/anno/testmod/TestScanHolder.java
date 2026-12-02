package io.anno.testmod;

public final class TestScanHolder {
    private TestScanHolder() {
    }

    @TestEntry("explicit-value")
    public static final String EXPLICIT = "explicit";

    @TestEntry
    public static final String DEFAULT = "default";
}
