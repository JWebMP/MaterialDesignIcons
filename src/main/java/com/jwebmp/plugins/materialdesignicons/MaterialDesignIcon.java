package com.jwebmp.plugins.materialdesignicons;

import com.jwebmp.core.base.html.Italic;
import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.core.base.interfaces.IIcon;

/**
 * A Google Material Design icon: an {@code <i>} element (<a href="https://html.spec.whatwg.org/multipage/text-level-semantics.html#the-i-element">WHATWG
 * HTML, the i element</a>) whose text is the ligature name of the chosen {@link MaterialDesignIcons} constant, rendered by
 * the font of the chosen {@link MaterialDesignIconThemes theme} from the {@code material-icons} npm package. The size and
 * colour scheme are applied both as the marker classes of the original Google stylesheet ({@code md-24}, {@code md-dark},
 * {@code md-inactive}) and as an inline style, because the npm package does not ship those classes.
 * <p>
 * Defaults: filled theme, 24 pixels, {@link MaterialDesignIconColours#Light} (a dark glyph), active, and the
 * {@code question_answer} icon when none is chosen.
 *
 * @param <J>
 * 		Always this type
 * @see <a href="https://google.github.io/material-design-icons/">Material Design Icons</a>
 */
public class MaterialDesignIcon<J extends MaterialDesignIcon<J>> extends Italic<J>
        implements IIcon<IComponentHierarchyBase<?, ?>, J> {
    private MaterialDesignIconThemes theme;
    private MaterialDesignIcons icon;
    private MaterialDesignIconSize size;
    private MaterialDesignIconColours colour;

    private boolean inactive;

    /**
     * Creates an icon with the default icon, filled theme, 24 pixels and the {@link MaterialDesignIconColours#Light} scheme.
     */
    public MaterialDesignIcon() {
        this(null);
    }

    /**
     * Creates an icon with the filled theme, 24 pixels and the {@link MaterialDesignIconColours#Light} scheme.
     *
     * @param icon
     * 		The icon, null for the default
     */
    public MaterialDesignIcon(MaterialDesignIcons icon) {
        this(MaterialDesignIconThemes.Filled, icon);
    }

    /**
     * Creates an icon with 24 pixels and the {@link MaterialDesignIconColours#Light} scheme.
     *
     * @param theme
     * 		The font family
     * @param icon
     * 		The icon, null for the default
     */
    public MaterialDesignIcon(MaterialDesignIconThemes theme, MaterialDesignIcons icon) {
        this(theme, icon, MaterialDesignIconSize.$24);
    }

    /**
     * Creates an icon with the {@link MaterialDesignIconColours#Light} scheme.
     *
     * @param theme
     * 		The font family
     * @param icon
     * 		The icon, null for the default
     * @param size
     * 		The pixel size
     */
    public MaterialDesignIcon(MaterialDesignIconThemes theme, MaterialDesignIcons icon, MaterialDesignIconSize size) {
        this(theme, icon, size, MaterialDesignIconColours.Light);
    }

    /**
     * Creates an icon.
     *
     * @param theme
     * 		The font family, null for filled
     * @param icon
     * 		The icon, null for the default
     * @param size
     * 		The pixel size, null for 24
     * @param colour
     * 		The colour scheme, null for {@link MaterialDesignIconColours#Light}
     */
    public MaterialDesignIcon(
            MaterialDesignIconThemes theme,
            MaterialDesignIcons icon,
            MaterialDesignIconSize size,
            MaterialDesignIconColours colour) {
        this.theme = theme;
        this.icon = icon;
        this.size = size;
        this.colour = colour;
    }

    /**
     * Applies the theme class, the size and colour marker classes and inline style, the ligature text and, when
     * {@link #isInactive()}, the {@code md-inactive} class. Missing values fall back to their defaults.
     */
    @Override
    public void preConfigure() {
        if (!isConfigured()) {
            addClass(effectiveTheme());
            addClass(effectiveColour());
            addClass(effectiveSize());
            if (inactive) {
                addClass("md-inactive");
            }
            if (icon == null) {
                icon = MaterialDesignIcons.question_answer;
            }
            addAttribute("style",
                    "font-size:" + effectiveSize().getPixels() + "px;color:"
                            + (inactive ? effectiveColour().getInactiveColour() : effectiveColour().getColour()) + ";");
            setText(icon.ligatureIn(effectiveTheme()));
        }
        super.preConfigure();
    }

    private MaterialDesignIconThemes effectiveTheme() {
        return theme == null ? MaterialDesignIconThemes.Filled : theme;
    }

    private MaterialDesignIconSize effectiveSize() {
        return size == null ? MaterialDesignIconSize.$24 : size;
    }

    private MaterialDesignIconColours effectiveColour() {
        return colour == null ? MaterialDesignIconColours.Light : colour;
    }

    /**
     * Returns the font family.
     *
     * @return The theme, null when the filled default applies
     */
    public MaterialDesignIconThemes getTheme() {
        return theme;
    }

    /**
     * Sets the font family; takes effect when the component is configured for rendering.
     *
     * @param theme
     * 		The theme, null for filled
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setTheme(MaterialDesignIconThemes theme) {
        this.theme = theme;
        return (J) this;
    }

    /**
     * Returns the icon.
     *
     * @return The icon, null when the {@code question_answer} default applies
     */
    public MaterialDesignIcons getIcon() {
        return icon;
    }

    /**
     * Sets the icon whose ligature is rendered; takes effect when the component is configured for rendering.
     *
     * @param icon
     * 		The icon, null for the default
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setIcon(MaterialDesignIcons icon) {
        this.icon = icon;
        return (J) this;
    }

    /**
     * Returns the pixel size.
     *
     * @return The size, null when the 24 pixel default applies
     */
    public MaterialDesignIconSize getSize() {
        return size;
    }

    /**
     * Sets the pixel size; takes effect when the component is configured for rendering.
     *
     * @param size
     * 		The size, null for 24 pixels
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setSize(MaterialDesignIconSize size) {
        this.size = size;
        return (J) this;
    }

    /**
     * Returns the colour scheme.
     *
     * @return The colour scheme, null when the {@link MaterialDesignIconColours#Light} default applies
     */
    public MaterialDesignIconColours getColour() {
        return colour;
    }

    /**
     * Sets the colour scheme; takes effect when the component is configured for rendering.
     *
     * @param colour
     * 		The colour scheme, null for {@link MaterialDesignIconColours#Light}
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setColour(MaterialDesignIconColours colour) {
        this.colour = colour;
        return (J) this;
    }

    /**
     * Whether the icon renders dimmed.
     *
     * @return true when the icon is marked inactive
     */
    public boolean isInactive() {
        return inactive;
    }

    /**
     * Marks the icon inactive, which dims its colour; takes effect when the component is configured for rendering.
     *
     * @param inactive
     * 		true to dim the icon
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setInactive(boolean inactive) {
        this.inactive = inactive;
        return (J) this;
    }

    /**
     * The CSS classes this icon renders, space separated.
     *
     * @return the theme class, colour class, size class and, when inactive, {@code md-inactive}
     */
    @Override
    public String getClassName() {
        return effectiveTheme() + " " + effectiveColour() + " " + effectiveSize() + (inactive ? " md-inactive" : "");
    }

    /**
     * The component that renders the icon, which is this element.
     *
     * @return this
     */
    @Override
    public IComponentHierarchyBase<?, ?> getIconComponent() {
        return this;
    }
}
