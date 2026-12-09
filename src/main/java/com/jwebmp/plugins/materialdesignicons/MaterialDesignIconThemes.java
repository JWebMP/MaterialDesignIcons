package com.jwebmp.plugins.materialdesignicons;

import com.jwebmp.core.base.interfaces.ICssClassName;

/**
 * The font family (theme) of a {@link MaterialDesignIcon}. Each constant renders the class the {@code material-icons}
 * npm package defines for that family, for example {@code material-icons-outlined}; the default
 * {@code material-icons.css} stylesheet declares all five fonts.
 */
public enum MaterialDesignIconThemes implements ICssClassName {
    /** The filled family, class {@code material-icons}. */
    Filled("material-icons"),
    /** The outlined family, class {@code material-icons-outlined}. */
    Outlined("material-icons-outlined"),
    /** The rounded family, class {@code material-icons-round}. */
    Rounded("material-icons-round"),
    /** The two tone family, class {@code material-icons-two-tone}. */
    TwoTone("material-icons-two-tone"),
    /** The sharp family, class {@code material-icons-sharp}. */
    Sharp("material-icons-sharp");

    private final String cssClass;

    MaterialDesignIconThemes(String cssClass) {
        this.cssClass = cssClass;
    }

    /**
     * The CSS class that selects this font family.
     *
     * @return the class name
     */
    @Override
    public String toString() {
        return cssClass;
    }
}
