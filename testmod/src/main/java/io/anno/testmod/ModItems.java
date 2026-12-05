package io.anno.testmod;

import io.anno.annolib.api.AnimatedTexture;
import io.anno.annolib.api.Compostable;
import io.anno.annolib.api.Fuel;
import io.anno.annolib.api.Model;
import io.anno.annolib.api.Register;
import io.anno.annolib.api.ShapelessRecipe;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.Texture;
import io.anno.annolib.api.Translation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

public final class ModItems {
    private ModItems() {
    }

    @Register(value = "ruby", tab = "testmod:main")
    @Translation(en = "Ruby", zhCn = "红宝石", value = {"ja_jp=ルビー"})
    @Tag("c:gems/ruby")
    @ShapelessRecipe(ingredients = "testmod:ruby_block", count = 9)
    @Fuel(burnTime = 1600)
    public static final Item RUBY = new Item(new Item.Properties());

    @Register(value = "ruby_apple", tab = "testmod:main")
    @Translation(en = "Ruby Apple", zhCn = "红宝石苹果")
    @Compostable(chance = 0.65F, villager = true)
    public static final Item RUBY_APPLE = new Item(new Item.Properties().food(
            new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build()));

    @Register(value = "ruby_sword_field", tab = "testmod:main")
    @Translation(en = "Ruby Sword (field)", zhCn = "红宝石剑（字段）")
    @Model(handheld = true)
    public static final Item RUBY_SWORD = new SwordItem(Tiers.DIAMOND, new Item.Properties());

    @Register(value = "ruby_wrapped", factory = RubyItemFactory.class)
    @Translation(en = "Wrapped Ruby", zhCn = "包装红宝石")
    @Model(texture = "item/ruby")
    public static Item RUBY_WRAPPED;

    @Register("ruby_copied")
    @Translation(en = "Copied Ruby", zhCn = "复制红宝石")
    @Model
    @Texture(source = "assets/testmod/textures/item/ruby.png")
    public static final Item RUBY_COPIED = new Item(new Item.Properties());

    @Register("ruby_animated")
    @Translation(en = "Animated Ruby", zhCn = "动态红宝石")
    @Model
    @AnimatedTexture(
            frames = {
                    "assets/testmod/textures/item/ruby.png",
                    "assets/testmod/textures/item/ruby_apple.png"
            },
            frametime = 10
    )
    public static final Item RUBY_ANIMATED = new Item(new Item.Properties());
}
