package io.anno.testmod;

import io.anno.annolib.api.ItemAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * Adds attack damage and mana to every item in {@code #minecraft:swords},
 * including vanilla and modded swords.
 */
@ItemAttributes(
        tags = "minecraft:swords",
        value = {
                @ItemAttributes.Modifier(
                        attribute = "minecraft:generic.attack_damage",
                        amount = 2.0,
                        operation = AttributeModifier.Operation.ADD_VALUE
                ),
                @ItemAttributes.Modifier(
                        attribute = "testmod:mana",
                        amount = 10.0,
                        operation = AttributeModifier.Operation.ADD_VALUE
                )
        }
)
public final class TestItemAttributeTweaks {
}
