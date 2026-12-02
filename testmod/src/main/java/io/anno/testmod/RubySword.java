package io.anno.testmod;

import io.anno.annolib.api.Model;
import io.anno.annolib.api.Register;
import io.anno.annolib.api.Translation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

/**
 * Class-style entry: AnnoLib creates the instance through the no-arg constructor.
 */
@Register(value = "ruby_sword", tab = "testmod:main")
@Translation(en = "Ruby Sword (class)", zhCn = "红宝石剑（类）")
@Model(handheld = true)
public class RubySword extends SwordItem {
    public RubySword() {
        super(Tiers.DIAMOND, new Item.Properties());
    }
}
