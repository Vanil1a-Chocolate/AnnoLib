package io.anno.testmod;

import io.scannerlib.api.ScanAnnotations;

/**
 * Tells ScannerLib to index {@link TestEntry} usages across all mods.
 */
@ScanAnnotations(TestEntry.class)
final class TestScanConfig {
    private TestScanConfig() {
    }
}
