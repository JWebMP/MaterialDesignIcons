package com.jwebmp.plugins.materialdesignicons;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test). The head links the stylesheet the configurator declares
 * with {@code @NgStyleSheet} and the npm dependency is the configurator's {@code @TsDependency} package.
 */
class MaterialDesignIconsBrowserFixtureTest {

    static String page(Page<?> page) {
        StringBuilder head = new StringBuilder();
        for (NgStyleSheet sheet : MaterialDesignIconsPageConfigurator.class.getAnnotationsByType(NgStyleSheet.class)) {
            assertTrue(sheet.value().startsWith("node_modules/"), sheet.value());
            head.append("<link rel=\"stylesheet\" href=\"/").append(sheet.value()).append("\">\n");
        }
        return page.toString(true).replace("</head>", head + "</head>");
    }

    static Map<String, String> declaredDependencies() {
        Map<String, String> deps = new TreeMap<>();
        for (TsDependency d : MaterialDesignIconsPageConfigurator.class.getAnnotationsByType(TsDependency.class)) {
            deps.put(d.value(), d.version());
        }
        assertFalse(deps.isEmpty(), "the configurator declares no npm package");
        return deps;
    }

    private static Page<?> newPage() {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        return page;
    }

    @Test
    @DisplayName("Every constant in every theme on one page")
    void everyConstantInEveryTheme() {
        Page<?> page = newPage();
        DivSimple<?> all = new DivSimple<>();
        all.setID("all");
        for (MaterialDesignIconThemes theme : MaterialDesignIconThemes.values()) {
            for (MaterialDesignIcons constant : MaterialDesignIcons.values()) {
                MaterialDesignIcon<?> icon = new MaterialDesignIcon<>(theme, constant);
                icon.addAttribute("data-icon", constant.name());
                icon.addAttribute("data-theme", theme.name());
                all.add(icon);
            }
        }
        page.getBody().add(all);
        BrowserFixture.write("material-design-icons-all", page(page), declaredDependencies());
    }

    @Test
    @DisplayName("Variants: size, colour scheme, inactive, accessibility attributes and defaults")
    void variants() {
        Page<?> page = newPage();
        DivSimple<?> div = new DivSimple<>();
        div.setID("variants");

        MaterialDesignIcon<?> plain = new MaterialDesignIcon<>(MaterialDesignIcons.home);
        plain.addAttribute("data-case", "plain");
        MaterialDesignIcon<?> big = new MaterialDesignIcon<>(MaterialDesignIconThemes.Filled, MaterialDesignIcons.home, MaterialDesignIconSize.$48);
        big.addAttribute("data-case", "big");
        MaterialDesignIcon<?> small = new MaterialDesignIcon<>(MaterialDesignIconThemes.Filled, MaterialDesignIcons.home, MaterialDesignIconSize.$18);
        small.addAttribute("data-case", "small");
        MaterialDesignIcon<?> dark = new MaterialDesignIcon<>(MaterialDesignIconThemes.Filled, MaterialDesignIcons.home, MaterialDesignIconSize.$24, MaterialDesignIconColours.Dark);
        dark.addAttribute("data-case", "dark");
        MaterialDesignIcon<?> inactive = new MaterialDesignIcon<>(MaterialDesignIconThemes.Outlined, MaterialDesignIcons.home);
        inactive.setInactive(true);
        inactive.addAttribute("data-case", "inactive");
        MaterialDesignIcon<?> decorative = new MaterialDesignIcon<>(MaterialDesignIcons.search);
        decorative.addAttribute("data-case", "decorative");
        decorative.addAttribute("aria-hidden", "true");
        MaterialDesignIcon<?> labelled = new MaterialDesignIcon<>(MaterialDesignIcons.search);
        labelled.addAttribute("data-case", "labelled");
        labelled.addAttribute("role", "img");
        labelled.addAttribute("aria-label", "Search");
        MaterialDesignIcon<?> unlabelled = new MaterialDesignIcon<>(MaterialDesignIcons.search);
        unlabelled.addAttribute("data-case", "unlabelled");
        MaterialDesignIcon<?> none = new MaterialDesignIcon<>();
        none.addAttribute("data-case", "none");
        MaterialDesignIcon<?> nulls = new MaterialDesignIcon<>(null, MaterialDesignIcons.home, null, null);
        nulls.addAttribute("data-case", "nulls");

        for (MaterialDesignIcon<?> i : java.util.List.of(plain, big, small, dark, inactive, decorative, labelled, unlabelled, none, nulls)) {
            div.add(i);
        }
        page.getBody().add(div);
        BrowserFixture.write("material-design-icons-variants", page(page), declaredDependencies());
    }
}
