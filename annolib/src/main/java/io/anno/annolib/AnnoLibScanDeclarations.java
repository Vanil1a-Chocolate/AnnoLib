package io.anno.annolib;

import io.anno.annolib.api.CreativeTab;
import io.anno.annolib.api.Register;
import io.anno.annolib.api.network.Packet;
import io.anno.annolib.api.network.PacketHandler;
import io.scannerlib.api.ScanAnnotations;

/**
 * Declares the annotation types that AnnoLib wants ScannerLib to scan globally.
 * ScannerLib reads this from mod scan data; it never needs to load this class
 * or depend on AnnoLib.
 */
@ScanAnnotations({Register.class, CreativeTab.class, Packet.class, PacketHandler.class})
final class AnnoLibScanDeclarations {
    private AnnoLibScanDeclarations() {
    }
}
