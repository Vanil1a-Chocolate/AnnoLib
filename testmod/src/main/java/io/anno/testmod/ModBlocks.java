package io.anno.testmod;

import io.anno.annolib.api.Register;
import io.anno.annolib.api.ShapedRecipe;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.TagType;
import io.anno.annolib.api.Translation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    private ModBlocks() {
    }

    @Register(value = "ruby_block", tab = "testmod:main")
    @Translation(en = "Block of Ruby", zhCn = "红宝石块")
    @Tag(value = "c:storage_blocks/ruby", type = {TagType.BLOCK, TagType.ITEM})
    @ShapedRecipe(pattern = {"###", "###", "###"}, key = {"#=testmod:ruby"})
    public static final Block RUBY_BLOCK = new Block(BlockBehaviour.Properties.of()
            .strength(5.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL));
}
