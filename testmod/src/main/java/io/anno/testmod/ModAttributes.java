package io.anno.testmod;

import io.anno.annolib.api.Register;
import io.anno.annolib.api.Translation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * Example custom attribute used by the weapon example.
 */
public final class ModAttributes {
    private ModAttributes() {
    }

    @Register("mana")
    @Translation(en = "Mana", zhCn = "魔力")
    public static final Attribute MANA = new RangedAttribute(
            "attribute.testmod.mana", 0.0D, 0.0D, 1000.0D).setSyncable(true);
}
