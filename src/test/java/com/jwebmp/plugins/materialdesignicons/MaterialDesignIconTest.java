package com.jwebmp.plugins.materialdesignicons;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.DivSimple;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.jwebmp.plugins.materialdesignicons.MaterialDesignIconColours.*;
import static com.jwebmp.plugins.materialdesignicons.MaterialDesignIconSize.*;
import static com.jwebmp.plugins.materialdesignicons.MaterialDesignIconThemes.*;
import static com.jwebmp.plugins.materialdesignicons.MaterialDesignIcons.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Keeps the plugin in step with the {@code material-icons} release it declares. The fixture
 * {@code material-icons-ligatures.txt} lists the font classes and ligature names of that release and is produced by
 * {@code src/tools/extract_material_icon_ligatures.py}, so an icon or theme that drifts (or a release bump without
 * regenerating the fixture) fails here.
 */
class MaterialDesignIconTest {

    private static final Set<String> ligatures = new HashSet<>();
    private static final Set<String> fontClasses = new HashSet<>();
    private static String fixtureVersion;
    private static String fixtureStylesheet;

    @BeforeAll
    static void loadFixture() {
        try (var in = MaterialDesignIconTest.class.getResourceAsStream("/material-icons-ligatures.txt")) {
            assertNotNull(in, "material-icons-ligatures.txt fixture is missing; run src/tools/extract_material_icon_ligatures.py");
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                if (line.startsWith("# package material-icons ")) {
                    fixtureVersion = line.substring("# package material-icons ".length()).trim();
                } else if (line.startsWith("# stylesheet ")) {
                    fixtureStylesheet = line.substring("# stylesheet ".length()).trim();
                } else if (line.startsWith("# classes ")) {
                    fontClasses.addAll(List.of(line.substring("# classes ".length()).trim().split(" ")));
                } else if (!line.isBlank() && !line.startsWith("#")) {
                    ligatures.add(line.trim());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String html(MaterialDesignIcon<?> icon) {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        page.getBody().add(new DivSimple<>().add(icon));
        return page.toString(true);
    }

    @Test
    void fixtureDescribesTheReleaseAndStylesheetThePluginDeclares() {
        TsDependency dependency = MaterialDesignIconsPageConfigurator.class.getAnnotation(TsDependency.class);
        NgStyleSheet css = MaterialDesignIconsPageConfigurator.class.getAnnotation(NgStyleSheet.class);
        assertEquals("material-icons", dependency.value());
        assertEquals("^" + fixtureVersion, dependency.version(),
                "@TsDependency and the fixture must describe the same material-icons release");
        assertEquals("node_modules/material-icons/" + fixtureStylesheet, css.value());
        assertTrue(ligatures.size() > 2000, "fixture should hold the whole font, found " + ligatures.size());
        assertEquals(5, fontClasses.size());
    }

    @Test
    void everyIconIsALigatureOfTheDeclaredFont() {
        List<String> missing = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (MaterialDesignIcons icon : MaterialDesignIcons.values()) {
            String ligature = icon.toString();
            if (!ligatures.contains(ligature)) {
                missing.add(icon.name() + " -> " + ligature);
            }
            assertTrue(seen.add(ligature), "two constants render the ligature " + ligature);
        }
        assertTrue(missing.isEmpty(), "constants without a ligature in material-icons " + fixtureVersion + ": " + missing);
        assertTrue(seen.size() > 900, "expected the shipped selection, found " + seen.size());
    }

    @Test
    void keywordAndDigitEscapesAreDroppedFromTheLigature() {
        assertEquals("3d_rotation", $3d_rotation.toString());
        assertEquals("home", home.toString());
        assertEquals("arrow_back", arrow_back.toString());
    }

    @Test
    void everyThemeIsAFontClassOfTheDeclaredStylesheet() {
        for (MaterialDesignIconThemes theme : MaterialDesignIconThemes.values()) {
            assertTrue(fontClasses.contains(theme.toString()), theme + " is not defined by the stylesheet " + fontClasses);
        }
        assertEquals(fontClasses.size(), MaterialDesignIconThemes.values().length);
        assertEquals("material-icons", Filled.toString());
        assertEquals("material-icons-two-tone", TwoTone.toString());
    }

    @Test
    void sizesAndColoursKeepTheirMarkerClassesAndDefineTheirInlineStyle() {
        assertEquals("md-18", $18.toString());
        assertEquals("md-48", $48.toString());
        assertEquals(36, $36.getPixels());
        assertEquals("md-dark", Light.toString());
        assertEquals("md-light", Dark.toString());
        assertNotEquals(Light.getColour(), Light.getInactiveColour());
        assertNotEquals(Dark.getColour(), Dark.getInactiveColour());
    }

    @Test
    void anIconRendersLigatureThemeSizeAndColourThroughAPage() {
        String html = html(new MaterialDesignIcon<>(TwoTone, contact_mail, $36, Dark));
        assertTrue(html.contains("<i "), html);
        assertTrue(html.contains("material-icons-two-tone"), html);
        assertTrue(html.contains("md-light"), html);
        assertTrue(html.contains("md-36"), html);
        assertTrue(html.contains("font-size:36px"), html);
        assertTrue(html.contains("color:rgba(255,255,255,1)"), html);
        assertTrue(html.contains(">contact_mail<"), html);
        assertFalse(html.contains("md-inactive"), html);
    }

    @Test
    void defaultsAreFilledTwentyFourPixelsAndADarkGlyph() {
        String html = html(new MaterialDesignIcon<>(home));
        assertTrue(html.contains("material-icons"), html);
        assertTrue(html.contains("md-24"), html);
        assertTrue(html.contains("md-dark"), html);
        assertTrue(html.contains("font-size:24px"), html);
        assertTrue(html.contains(">home<"), html);
    }

    @Test
    void inactiveDimsTheColour() {
        String html = html(new MaterialDesignIcon<>(Outlined, home).setInactive(true));
        assertTrue(html.contains("md-inactive"), html);
        assertTrue(html.contains("color:" + Light.getInactiveColour()), html);
        assertFalse(html.contains("color:" + Light.getColour() + ";"), html);
    }

    @Test
    void missingValuesFallBackToTheDefaultsInsteadOfFailing() {
        MaterialDesignIcon<?> icon = new MaterialDesignIcon<>(null, null, null, null);
        assertEquals("material-icons md-dark md-24", icon.getClassName());
        String html = html(icon);
        assertTrue(html.contains(">question_answer<"), html);
        assertTrue(html.contains("material-icons"), html);
        assertTrue(html.contains("font-size:24px"), html);
    }

    @Test
    void settersReturnThisAndGettersReflectThem() {
        MaterialDesignIcon<?> icon = new MaterialDesignIcon<>();
        assertSame(icon, icon.setTheme(Sharp));
        assertSame(icon, icon.setIcon(search));
        assertSame(icon, icon.setSize($48));
        assertSame(icon, icon.setColour(Dark));
        assertSame(icon, icon.setInactive(true));
        assertEquals(Sharp, icon.getTheme());
        assertEquals(search, icon.getIcon());
        assertEquals($48, icon.getSize());
        assertEquals(Dark, icon.getColour());
        assertTrue(icon.isInactive());
        assertEquals("material-icons-sharp md-light md-48 md-inactive", icon.getClassName());
        assertSame(icon, icon.getIconComponent());
    }
}
