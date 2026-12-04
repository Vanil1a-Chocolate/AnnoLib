package io.anno.annolib.mixin;

import io.anno.annolib.mixin.api.MixinItemBehavior;
import io.scannerlib.api.ScanAnnotations;

@ScanAnnotations(MixinItemBehavior.class)
final class MixinScanDeclarations {
    private MixinScanDeclarations() {
    }
}
