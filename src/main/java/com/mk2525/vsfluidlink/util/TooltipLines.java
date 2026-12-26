package com.mk2525.vsfluidlink.util;

import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * An item tooltip draws one line per component and shows a line break inside one as a box. This makes a component of
 * each line of a translated text, in the language in use, so a translation may have more or fewer lines than the English.
 */
public final class TooltipLines {
    private TooltipLines() {}

    public static List<Component> of(String translationKey) {
        return Component.translatable(translationKey).getString().lines()
                .map(line -> (Component) Component.literal(line.stripTrailing()))
                .toList();
    }
}
