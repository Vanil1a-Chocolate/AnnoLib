package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Defines a creative mode tab for the owning mod.
 *
 * <pre>{@code
 * @CreativeTab(value = "main", icon = "ruby")
 * @Translation(en = "Test Mod", zhCn = "测试模组")
 * public final class ModTabs {}
 * }</pre>
 *
 * <p>Entries are added with {@code @Register(tab = "testmod:main")}.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface CreativeTab {
    /**
     * Tab id. A value without a namespace uses the owning mod's namespace.
     * The {@code minecraft} and {@code neoforge} namespaces are reserved.
     */
    String value();

    /**
     * Item id used as the tab icon. A value without a namespace uses the
     * owning mod's namespace. When empty, the first entry in the tab is used.
     */
    String icon() default "";
}
