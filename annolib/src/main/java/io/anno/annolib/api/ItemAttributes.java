package io.anno.annolib.api;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Adds attribute modifiers to matching items, including vanilla and other
 * mods' items.
 *
 * <pre>{@code
 * @ItemAttributes(
 *         items = "minecraft:diamond_sword",
 *         value = @ItemAttributes.Modifier(
 *                 attribute = "minecraft:generic.attack_damage",
 *                 amount = 2.0
 *         )
 * )
 * public final class VanillaSwordTweaks {
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ItemAttributes {
    /**
     * Item namespaces to match. Empty matches every item.
     */
    String[] mods() default {};

    /**
     * Item ids to match. A trailing {@code *} acts as a prefix wildcard.
     * Empty matches every item.
     */
    String[] items() default {};

    /**
     * Item tags to match, with or without a leading {@code #}.
     * Empty matches every item.
     */
    String[] tags() default {};

    /**
     * Attribute modifiers to add.
     */
    Modifier[] value();

    /**
     * One attribute modifier.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({})
    @interface Modifier {
        /**
         * Attribute id, for example {@code minecraft:generic.attack_damage}.
         * A value without a namespace uses {@code minecraft}.
         */
        String attribute();

        double amount();

        AttributeModifier.Operation operation() default AttributeModifier.Operation.ADD_VALUE;

        EquipmentSlotGroup slot() default EquipmentSlotGroup.MAINHAND;

        /**
         * Optional modifier id. Empty generates one from the owning mod, item,
         * attribute and modifier index.
         */
        String id() default "";
    }
}
