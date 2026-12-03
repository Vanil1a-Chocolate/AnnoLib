package io.anno.testmod;

import io.anno.annolib.api.ItemAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

@ItemAttributes(
        items = "minecraft:diamond_sword",
        value = @ItemAttributes.Modifier(
                attribute = "minecraft:generic.attack_damage",
                amount = 2.0,
                operation = AttributeModifier.Operation.ADD_VALUE
        )
)
public final class TestItemAttributeTweaks {
}
