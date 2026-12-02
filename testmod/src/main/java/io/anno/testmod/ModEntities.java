package io.anno.testmod;

import io.anno.annolib.api.Register;
import io.anno.annolib.api.SpawnEgg;
import io.anno.annolib.api.Translation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.Cow;

public final class ModEntities {
    private ModEntities() {
    }

    @Register("ruby_cow")
    @Translation(en = "Ruby Cow", zhCn = "红宝石牛")
    @SpawnEgg(background = 0x8B0000, highlight = 0xFF5555, tab = "testmod:main")
    public static final EntityType<Cow> RUBY_COW = EntityType.Builder
            .of(Cow::new, MobCategory.CREATURE)
            .sized(0.9F, 1.4F)
            .build("ruby_cow");
}
