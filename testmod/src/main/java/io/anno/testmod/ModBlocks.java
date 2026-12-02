package io.anno.testmod;

import io.anno.annolib.api.Flammable;
import io.anno.annolib.api.Model;
import io.anno.annolib.api.ModelType;
import io.anno.annolib.api.Register;
import io.anno.annolib.api.ShapedRecipe;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.TagType;
import io.anno.annolib.api.Translation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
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

    @Register(value = "ruby_stairs", tab = "testmod:main")
    @Translation(en = "Ruby Stairs", zhCn = "红宝石楼梯")
    @Model(type = ModelType.STAIRS)
    public static final Block RUBY_STAIRS = new StairBlock(RUBY_BLOCK.defaultBlockState(),
            BlockBehaviour.Properties.of()
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL));

    @Register(value = "ruby_slab", tab = "testmod:main")
    @Translation(en = "Ruby Slab", zhCn = "红宝石台阶")
    @Model(type = ModelType.SLAB)
    public static final Block RUBY_SLAB = new SlabBlock(BlockBehaviour.Properties.of()
            .strength(5.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL));

    @Register(value = "ruby_fence", tab = "testmod:main")
    @Translation(en = "Ruby Fence", zhCn = "红宝石栅栏")
    @Model(type = ModelType.FENCE)
    @Flammable(encouragement = 5, flammability = 20)
    public static final Block RUBY_FENCE = new FenceBlock(BlockBehaviour.Properties.of()
            .strength(5.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL));
}
