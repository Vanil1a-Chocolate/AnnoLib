package io.anno.annolib.internal.feature;

import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.EntryDeclaration;
import io.anno.annolib.internal.ScannedEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.item.BlockItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Applies annotation-driven block flammability.
 */
public final class FlammableService {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLib");

    private FlammableService() {
    }

    public static void apply(List<ScannedEntry> entries) {
        FireBlock fire = null;
        for (ScannedEntry entry : entries) {
            EntryDeclaration.FlammableData data = entry.flammable();
            if (data == null) {
                continue;
            }
            Block block;
            if (entry.value() instanceof Block value) {
                block = value;
            } else if (entry.value() instanceof BlockItem blockItem) {
                block = blockItem.getBlock();
            } else {
                throw new AnnoLibException("@Flammable requires a Block or BlockItem entry: " + entry);
            }
            if (fire == null) {
                fire = (FireBlock) Blocks.FIRE;
            }
            fire.setFlammable(block, data.encouragement(), data.flammability());
            LOGGER.debug("[AnnoLib] Applied flammability {} to {}", data, entry);
        }
    }
}
