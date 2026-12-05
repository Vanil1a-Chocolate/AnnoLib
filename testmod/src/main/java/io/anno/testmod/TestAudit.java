package io.anno.testmod;

import com.mojang.logging.LogUtils;
import io.anno.annolib.AnnoLib;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.slf4j.Logger;

/**
 * Runtime audit for the test mod. Every check is logged as PASS/FAIL; a
 * failure aborts server startup so regressions cannot pass silently.
 */
public final class TestAudit {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static int passed;
    private static int failed;

    private TestAudit() {
    }

    public static void onServerStarted(MinecraftServer server) {
        passed = 0;
        failed = 0;

        check("register.item", id(ModItems.RUBY).equals(id("ruby")));
        check("register.block", id(ModBlocks.RUBY_BLOCK).equals(id("ruby_block")));
        check("register.class", AnnoLib.get(RubySword.class) != null);
        check("register.namespace", id(ModItems.RUBY).getNamespace().equals("testmod"));

        check("factory.field", ModItems.RUBY_WRAPPED != null
                && ModItems.RUBY_WRAPPED == BuiltInRegistries.ITEM.get(id("ruby_wrapped"))
                && ModItems.RUBY_WRAPPED instanceof WrappedRubyItem
                && ModItems.RUBY_WRAPPED.getDefaultMaxStackSize() == 16);
        check("intercept.hooks", RubyWrappedInterceptor.beforeCalled && RubyWrappedInterceptor.afterCalled);

        Item egg = BuiltInRegistries.ITEM.get(id("ruby_cow_spawn_egg"));
        check("spawn_egg.item", egg != null && egg != Items.AIR && egg instanceof DeferredSpawnEggItem);
        check("spawn_egg.entity", BuiltInRegistries.ENTITY_TYPE.containsKey(id("ruby_cow")));

        boolean entityAttributes;
        try {
            EntityType<?> rubyCowType = BuiltInRegistries.ENTITY_TYPE.get(id("ruby_cow"));
            if (rubyCowType == null) {
                entityAttributes = false;
            } else {
                @SuppressWarnings("unchecked")
                EntityType<? extends LivingEntity> livingType = (EntityType<? extends LivingEntity>) rubyCowType;
                entityAttributes = DefaultAttributes.getSupplier(livingType).getValue(Attributes.MAX_HEALTH) == 30.0D;
            }
        } catch (Throwable throwable) {
            LOGGER.error("[test-audit] entity attributes check failed", throwable);
            entityAttributes = false;
        }
        check("entity_attributes", entityAttributes);

        ItemStack ruby = new ItemStack(ModItems.RUBY);
        check("tag.item", ruby.is(TagKey.create(Registries.ITEM, tag("c:gems/ruby"))));
        check("tag.block_item", new ItemStack(ModBlocks.RUBY_BLOCK).is(
                TagKey.create(Registries.ITEM, tag("c:storage_blocks/ruby"))));
        check("tag.block", ModBlocks.RUBY_BLOCK.defaultBlockState().is(
                TagKey.create(Registries.BLOCK, tag("c:storage_blocks/ruby"))));
        check("tag.targets", new ItemStack(Items.DIAMOND).is(
                TagKey.create(Registries.ITEM, tag("c:gems")))
                && new ItemStack(Items.EMERALD).is(
                TagKey.create(Registries.ITEM, tag("c:gems"))));
        check("tag.block_targets", ModBlocks.RUBY_BLOCK.defaultBlockState().is(
                TagKey.create(Registries.BLOCK, id("ruby_blocks"))));

        check("recipe.shaped", server.getRecipeManager().byKey(id("ruby_block"))
                .map(holder -> holder.value() instanceof ShapedRecipe)
                .orElse(false));
        check("recipe.shapeless", server.getRecipeManager().byKey(id("ruby"))
                .map(holder -> holder.value() instanceof ShapelessRecipe)
                .orElse(false));
        check("recipe.smelting", server.getRecipeManager().byKey(id("redstone_from_ruby_smelting"))
                .map(holder -> holder.value().getType() == RecipeType.SMELTING)
                .orElse(false));
        check("recipe.smoking", server.getRecipeManager().byKey(id("apple_from_ruby_apple_smoking"))
                .map(holder -> holder.value().getType() == RecipeType.SMOKING)
                .orElse(false));
        check("recipe.stonecutting", server.getRecipeManager().byKey(id("ruby_slab_from_ruby_block_stonecutting"))
                .map(holder -> holder.value().getType() == RecipeType.STONECUTTING)
                .orElse(false));

        check("data_map.fuel", ruby.getBurnTime(RecipeType.SMELTING) == 1600);
        check("data_map.compost", ComposterBlock.getValue(new ItemStack(ModItems.RUBY_APPLE)) == 0.65F);

        FireBlock fire = (FireBlock) Blocks.FIRE;
        check("flammable.ignite", fire.getIgniteOdds(ModBlocks.RUBY_FENCE.defaultBlockState()) == 5);
        check("flammable.burn", fire.getBurnOdds(ModBlocks.RUBY_FENCE.defaultBlockState()) == 20);

        check("creative_tab", BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(id("main")));
        check("command", server.getCommands().getDispatcher().getRoot().getChild("ruby") != null);
        boolean commandExecuted;
        try {
            commandExecuted = server.getCommands().getDispatcher().execute(
                    "ruby", server.createCommandSourceStack()) == 1;
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            commandExecuted = false;
        }
        check("command.execute", commandExecuted);

        check("config.loaded", TestConfig.SPEC.isLoaded());
        check("config.values", TestConfig.RUBY_ENABLED.get() && TestConfig.RUBY_DAMAGE_BONUS.get() == 2.0D);

        check("item_components", new ItemStack(Items.APPLE).getMaxStackSize() == 16);
        check("item_attributes", new ItemStack(Items.DIAMOND_SWORD).getAttributeModifiers().modifiers().stream()
                .anyMatch(entry -> entry.attribute().is(Attributes.ATTACK_DAMAGE)
                        && entry.modifier().amount() == 2.0D
                        && entry.slot() == EquipmentSlotGroup.MAINHAND));
        check("item_attributes.mana", new ItemStack(Items.DIAMOND_SWORD).getAttributeModifiers().modifiers().stream()
                .anyMatch(entry -> entry.attribute().value() == ModAttributes.MANA
                        && entry.modifier().amount() == 10.0D
                        && entry.slot() == EquipmentSlotGroup.MAINHAND));
        check("item_attributes.tags", new ItemStack(Items.IRON_SWORD).getAttributeModifiers().modifiers().stream()
                .anyMatch(entry -> entry.attribute().value() == ModAttributes.MANA
                        && entry.modifier().amount() == 10.0D));
        check("texture.items", BuiltInRegistries.ITEM.containsKey(id("ruby_copied"))
                && BuiltInRegistries.ITEM.containsKey(id("ruby_animated")));

        FakePlayer fakePlayer = FakePlayerFactory.getMinecraft(server.overworld());
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, sword);

        boolean useIntercepted;
        try {
            useIntercepted = sword.use(server.overworld(), fakePlayer, InteractionHand.MAIN_HAND)
                    .getResult().consumesAction() && TestMixinItemBehavior.useCalled;
        } catch (Throwable throwable) {
            LOGGER.error("[test-audit] Item.use mixin failed", throwable);
            useIntercepted = false;
        }
        check("mixin.item_use", useIntercepted);

        boolean passThrough;
        try {
            ItemStack stick = new ItemStack(Items.STICK);
            fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, stick);
            passThrough = stick.use(server.overworld(), fakePlayer, InteractionHand.MAIN_HAND)
                    .getResult() == InteractionResult.PASS
                    && TestMixinPassThroughBehavior.called;
        } catch (Throwable throwable) {
            LOGGER.error("[test-audit] Item.use pass-through failed", throwable);
            passThrough = false;
        }
        check("mixin.pass_through", passThrough);

        boolean useOnIntercepted;
        try {
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(fakePlayer.blockPosition()),
                    net.minecraft.core.Direction.UP, fakePlayer.blockPosition(), false);
            UseOnContext useOnContext = new UseOnContext(server.overworld(), fakePlayer,
                    InteractionHand.MAIN_HAND, sword, hit);
            useOnIntercepted = sword.useOn(useOnContext).consumesAction()
                    && TestMixinItemBehavior.useOnCalled;
        } catch (Throwable throwable) {
            LOGGER.error("[test-audit] Item.useOn mixin failed", throwable);
            useOnIntercepted = false;
        }
        check("mixin.item_use_on", useOnIntercepted);

        LOGGER.info("[test-audit] {} passed, {} failed", passed, failed);
        if (failed > 0) {
            if (Boolean.getBoolean("testmod.audit.exit")) {
                Runtime.getRuntime().halt(1);
            }
            throw new IllegalStateException("AnnoLib test audit failed: " + failed + " check(s)");
        }
        if (Boolean.getBoolean("testmod.audit.exit")) {
            LOGGER.info("[test-audit] stopping server after successful audit");
            Thread exit = new Thread(() -> {
                try {
                    Thread.sleep(5000L);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                Runtime.getRuntime().halt(0);
            }, "testmod-audit-exit");
            exit.setDaemon(true);
            exit.start();
            server.execute(server::stopServer);
        }
    }

    private static ResourceLocation id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }

    private static ResourceLocation id(net.minecraft.world.level.block.Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("testmod", path);
    }

    private static ResourceLocation tag(String id) {
        return ResourceLocation.parse(id);
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            LOGGER.info("[test-audit] PASS {}", name);
        } else {
            failed++;
            LOGGER.error("[test-audit] FAIL {}", name);
        }
    }
}
