package io.anno.testmod.client;

import com.mojang.logging.LogUtils;
import io.anno.testmod.TestConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import org.slf4j.Logger;

import java.util.Arrays;
import java.util.List;

/**
 * Client-side audit for resources and registrations that only exist on the
 * client, such as key mappings and generated resource files.
 */
public final class TestClientAudit {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static int passed;
    private static int failed;

    private TestClientAudit() {
    }

    public static void run() {
        passed = 0;
        failed = 0;

        KeyMapping[] mappings = Minecraft.getInstance().options.keyMappings;
        check("key_mapping", Arrays.stream(mappings)
                .anyMatch(mapping -> mapping.getName().equals("key.testmod.ruby")));

        CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(
                ResourceLocation.fromNamespaceAndPath("testmod", "main"));
        if (tab != null && Minecraft.getInstance().getConnection() != null
                && Minecraft.getInstance().level != null) {
            FeatureFlagSet features = Minecraft.getInstance().getConnection().enabledFeatures();
            HolderLookup.Provider holders = Minecraft.getInstance().level.registryAccess();
            tab.buildContents(new CreativeModeTab.ItemDisplayParameters(features,
                    Minecraft.getInstance().player != null
                            && Minecraft.getInstance().player.canUseGameMasterBlocks(), holders));
        }
        check("creative_tab.contents", tab != null && tab.getDisplayItems().size() == 9);

        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        check("resource.item_model", resources.getResource(
                ResourceLocation.fromNamespaceAndPath("testmod", "models/item/ruby.json")).isPresent());
        check("resource.blockstate", resources.getResource(
                ResourceLocation.fromNamespaceAndPath("testmod", "blockstates/ruby_stairs.json")).isPresent());
        check("resource.spawn_egg_model", resources.getResource(
                ResourceLocation.fromNamespaceAndPath("testmod", "models/item/ruby_cow_spawn_egg.json")).isPresent());
        check("resource.texture_static", resources.getResource(
                ResourceLocation.fromNamespaceAndPath("testmod", "textures/item/ruby_copied.png")).isPresent());
        check("resource.texture_animated", resources.getResource(
                ResourceLocation.fromNamespaceAndPath("testmod", "textures/item/ruby_animated.png")).isPresent());
        check("resource.texture_animated_meta", resources.getResource(
                ResourceLocation.fromNamespaceAndPath("testmod", "textures/item/ruby_animated.png.mcmeta")).isPresent());
        check("resource.lang_en", resources.getResource(
                ResourceLocation.fromNamespaceAndPath("testmod", "lang/en_us.json")).isPresent());
        check("resource.lang_zh", resources.getResource(
                ResourceLocation.fromNamespaceAndPath("testmod", "lang/zh_cn.json")).isPresent());

        check("config.client", TestConfig.SPEC.isLoaded() && TestConfig.RUBY_ENABLED.get());

        List<Component> tooltip = new ItemStack(Items.DIAMOND_SWORD).getTooltipLines(
                Item.TooltipContext.EMPTY, null, TooltipFlag.Default.NORMAL);
        check("item_tooltip", tooltip.stream().anyMatch(line -> line.getString().contains("+10")));
        check("item_tooltip.lang", tooltip.stream().anyMatch(line -> {
            String text = line.getString();
            return text.contains("Mana") || text.contains("魔力");
        }));

        LOGGER.info("[test-audit-client] {} passed, {} failed", passed, failed);
        if (failed > 0) {
            throw new IllegalStateException("AnnoLib client audit failed: " + failed + " check(s)");
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            LOGGER.info("[test-audit-client] PASS {}", name);
        } else {
            failed++;
            LOGGER.error("[test-audit-client] FAIL {}", name);
        }
    }
}
