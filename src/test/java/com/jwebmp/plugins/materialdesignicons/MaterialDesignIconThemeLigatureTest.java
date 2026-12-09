package com.jwebmp.plugins.materialdesignicons;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.html.DivSimple;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A handful of icons are named differently in the font of another theme. The browser spec
 * {@code material-design-icons.spec.mjs} proves in Chrome that every constant draws a glyph in every theme font; these tests
 * keep the mapping itself.
 */
class MaterialDesignIconThemeLigatureTest {

    private static String html(MaterialDesignIcon<?> icon) {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        page.getBody().add(new DivSimple<>().add(icon));
        return page.toString(true);
    }

    @Test
    void theFilledFontKeepsTheLegacyNames() {
        assertEquals("info_outline", MaterialDesignIcons.info_outline.ligatureIn(MaterialDesignIconThemes.Filled));
        assertEquals("pie_chart_outlined", MaterialDesignIcons.pie_chart_outlined.ligatureIn(MaterialDesignIconThemes.Filled));
        assertEquals("info_outline", MaterialDesignIcons.info_outline.ligatureIn(null));
    }

    @Test
    void theOutlinedFontDropsTheOutlineSuffixOfTheFourLegacyIcons() {
        assertEquals("info", MaterialDesignIcons.info_outline.ligatureIn(MaterialDesignIconThemes.Outlined));
        assertEquals("label", MaterialDesignIcons.label_outline.ligatureIn(MaterialDesignIconThemes.Outlined));
        assertEquals("lightbulb", MaterialDesignIcons.lightbulb_outline.ligatureIn(MaterialDesignIconThemes.Outlined));
        assertEquals("lock", MaterialDesignIcons.lock_outline.ligatureIn(MaterialDesignIconThemes.Outlined));
        // the other fonts do have those names
        assertEquals("info_outline", MaterialDesignIcons.info_outline.ligatureIn(MaterialDesignIconThemes.Rounded));
        // other outline icons are untouched in the outlined font
        assertEquals("help_outline", MaterialDesignIcons.help_outline.ligatureIn(MaterialDesignIconThemes.Outlined));
    }

    @Test
    void everyNonFilledFontNamesThePieChartOutlineDifferently() {
        for (MaterialDesignIconThemes theme : MaterialDesignIconThemes.values()) {
            if (theme != MaterialDesignIconThemes.Filled) {
                assertEquals("pie_chart_outline", MaterialDesignIcons.pie_chart_outlined.ligatureIn(theme), theme.name());
            }
        }
    }

    @Test
    void theRenderedTextIsTheLigatureOfTheChosenTheme() {
        String outlined = html(new MaterialDesignIcon<>(MaterialDesignIconThemes.Outlined, MaterialDesignIcons.lock_outline));
        assertTrue(outlined.contains(">lock</i>"), outlined);
        String filled = html(new MaterialDesignIcon<>(MaterialDesignIconThemes.Filled, MaterialDesignIcons.lock_outline));
        assertTrue(filled.contains(">lock_outline</i>"), filled);
    }
}
