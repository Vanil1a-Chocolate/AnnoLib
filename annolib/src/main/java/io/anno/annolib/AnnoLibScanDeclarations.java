package io.anno.annolib;

import io.anno.annolib.api.Command;
import io.anno.annolib.api.Config;
import io.anno.annolib.api.CookingRecipe;
import io.anno.annolib.api.CreativeTab;
import io.anno.annolib.api.EntityAttributes;
import io.anno.annolib.api.Intercept;
import io.anno.annolib.api.ItemAttributes;
import io.anno.annolib.api.ItemComponents;
import io.anno.annolib.api.KeyMapping;
import io.anno.annolib.api.Lang;
import io.anno.annolib.api.Register;
import io.anno.annolib.api.StonecuttingRecipe;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.ItemTooltip;
import io.anno.annolib.api.network.Packet;
import io.anno.annolib.api.network.PacketHandler;
import io.scannerlib.api.ScanAnnotations;

/**
 * Declares the annotation types that AnnoLib wants ScannerLib to scan globally.
 * ScannerLib reads this from mod scan data; it never needs to load this class
 * or depend on AnnoLib.
 */
@ScanAnnotations({Register.class, CreativeTab.class, Packet.class, PacketHandler.class,
        Command.class, KeyMapping.class, Config.class, Intercept.class,
        ItemAttributes.class, ItemComponents.class, Tag.class, ItemTooltip.class,
        Lang.class, CookingRecipe.class, StonecuttingRecipe.class, EntityAttributes.class})
final class AnnoLibScanDeclarations {
    private AnnoLibScanDeclarations() {
    }
}
