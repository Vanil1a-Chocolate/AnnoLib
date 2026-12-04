package io.anno.annolib.api;

import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Callback used by {@link ItemTooltip} to append or modify tooltip lines.
 */
@FunctionalInterface
public interface ItemTooltipHandler {
    void append(ItemTooltipEvent event);
}
