package io.anno.testmod;

import io.anno.annolib.api.CookingRecipe;
import io.anno.annolib.api.StonecuttingRecipe;

/**
 * Standalone recipe examples. Each nested class is a separate annotation
 * carrier, so multiple recipes can target the same input/result.
 */
public final class TestRecipes {
    private TestRecipes() {
    }

    @CookingRecipe(
            type = CookingRecipe.Type.SMELTING,
            input = "testmod:ruby",
            result = "minecraft:redstone",
            experience = 0.7F
    )
    static final class RubySmelting {
    }

    @CookingRecipe(
            type = CookingRecipe.Type.SMOKING,
            input = "testmod:ruby_apple",
            result = "minecraft:apple",
            experience = 0.35F
    )
    static final class RubyAppleSmoking {
    }

    @StonecuttingRecipe(
            input = "testmod:ruby_block",
            result = "testmod:ruby_slab",
            count = 2
    )
    static final class RubySlabStonecutting {
    }

    @StonecuttingRecipe(
            input = "testmod:ruby_block",
            result = "testmod:ruby_stairs"
    )
    static final class RubyStairsStonecutting {
    }
}
