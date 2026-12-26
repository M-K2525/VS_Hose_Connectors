package com.mk2525.vsfluidlink;

import com.mk2525.vsfluidlink.registry.ModBlocks;
import com.mk2525.vsfluidlink.util.TooltipLines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TooltipLinesTest {
    private static final String KEY = "item.vsfluidlink.hose_connector.tooltip";
    private final Language original = Language.getInstance();

    @AfterEach void restoreLanguage() { Language.inject(original); }

    @Test void everyLineIsAComponentOfItsOwn() {
        speak(Map.of(KEY, "First. \nSecond.\nThird."));
        assertEquals(List.of("First.", "Second.", "Third."), texts(TooltipLines.of(KEY)));
    }

    @Test void aTranslationMayHaveAnotherNumberOfLines() {
        speak(Map.of(KEY, "Одна строка."));
        assertEquals(List.of("Одна строка."), texts(TooltipLines.of(KEY)));
        speak(Map.of(KEY, "Раз.\nДва.\nТри.\nЧетыре."));
        assertEquals(List.of("Раз.", "Два.", "Три.", "Четыре."), texts(TooltipLines.of(KEY)));
    }

    @Test void everyConnectorShowsItsTooltipWithoutLineBreaks() throws IOException {
        // A test loads the game's own texts alone, so the mod's English is read from its file.
        var english = new HashMap<String, String>();
        try (var file = TooltipLines.class.getResourceAsStream("/assets/vsfluidlink/lang/en_us.json")) {
            Language.loadFromJson(file, english::put);
        }
        speak(english);
        assertEquals(8, ModBlocks.ITEMS.getEntries().size());
        for (var entry : ModBlocks.ITEMS.getEntries()) {
            var tooltip = new ArrayList<Component>();
            entry.get().appendHoverText(new ItemStack(entry.get()), Item.TooltipContext.EMPTY, tooltip, TooltipFlag.NORMAL);
            var lines = texts(tooltip);
            assertTrue(lines.size() > 1, entry.getId() + ": " + lines);
            assertTrue(lines.stream().noneMatch(line -> line.contains("\n")), entry.getId() + ": " + lines);
        }
    }

    private static List<String> texts(List<Component> components) {
        return components.stream().map(Component::getString).toList();
    }

    private static void speak(Map<String, String> texts) {
        Language.inject(new Language() {
            @Override public Map<String, String> getLanguageData() { return texts; }
            @Override public String getOrDefault(String key, String fallback) { return texts.getOrDefault(key, fallback); }
            @Override public boolean has(String key) { return texts.containsKey(key); }
            @Override public boolean isDefaultRightToLeft() { return false; }
            @Override public FormattedCharSequence getVisualOrder(FormattedText text) { return FormattedCharSequence.EMPTY; }
            @Override public Component getComponent(String key) { return Component.literal(getOrDefault(key)); }
        });
    }
}
