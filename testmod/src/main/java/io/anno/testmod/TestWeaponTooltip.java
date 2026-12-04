package io.anno.testmod;

import io.anno.annolib.api.ItemTooltip;
import io.anno.annolib.api.ItemTooltipHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Adds a mana line to every item in {@code #minecraft:swords}. The mana value
 * is read from the attribute modifiers added by {@link TestItemAttributeTweaks},
 * so the tooltip always shows the real total.
 */
@ItemTooltip(tags = "minecraft:swords")
public final class TestWeaponTooltip implements ItemTooltipHandler {
    @Override
    public void append(ItemTooltipEvent event) {
        double mana = event.getItemStack().getAttributeModifiers().modifiers().stream()
                .filter(entry -> entry.attribute().value() == ModAttributes.MANA)
                .mapToDouble(entry -> entry.modifier().amount())
                .sum();
        if (mana > 0.0D) {
            event.getToolTip().add(Component.translatable("attribute.testmod.mana")
                    .append(Component.literal(": +" + format(mana)))
                    .withStyle(ChatFormatting.BLUE));
        }
    }

    private static String format(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }
}
