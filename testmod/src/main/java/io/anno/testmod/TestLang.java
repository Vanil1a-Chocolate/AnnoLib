package io.anno.testmod;

import io.anno.annolib.api.Lang;

@Lang(entries = {
        @Lang.Entry(key = "tooltip.testmod.mana", en = "Mana", zhCn = "魔力"),
        @Lang.Entry(key = "tooltip.testmod.weapon", en = "AnnoLib Weapon", zhCn = "AnnoLib 武器")
})
public final class TestLang {
    private TestLang() {
    }
}
