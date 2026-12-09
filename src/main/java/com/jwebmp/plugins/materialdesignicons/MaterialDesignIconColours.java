package com.jwebmp.plugins.materialdesignicons;

import com.jwebmp.core.base.interfaces.ICssClassName;

/**
 * The glyph colour scheme of a {@link MaterialDesignIcon}, following the Material Design icon guidelines. The class
 * names are the ones of the original Google icon stylesheet; because the {@code material-icons} npm package does not
 * ship them, {@link MaterialDesignIcon} also applies the matching inline colour.
 */
public enum MaterialDesignIconColours implements ICssClassName {
    /** A light glyph for use on dark backgrounds ({@code md-light}, white). */
    Dark("md-light", "rgba(255,255,255,1)", "rgba(255,255,255,0.3)"),
    /** A dark glyph for use on light backgrounds ({@code md-dark}, 54% black); the default. */
    Light("md-dark", "rgba(0,0,0,0.54)", "rgba(0,0,0,0.26)"),
    ;
    private final String value;
    private final String colour;
    private final String inactiveColour;

    MaterialDesignIconColours(String value, String colour, String inactiveColour) {
        this.value = value;
        this.colour = colour;
        this.inactiveColour = inactiveColour;
    }

    /**
     * The CSS colour of an active glyph in this scheme.
     *
     * @return a CSS colour value
     */
    public String getColour() {
        return colour;
    }

    /**
     * The CSS colour of a glyph marked inactive in this scheme.
     *
     * @return a CSS colour value
     */
    public String getInactiveColour() {
        return inactiveColour;
    }

    /**
     * The CSS marker class of this scheme.
     *
     * @return {@code md-light} for {@link #Dark} and {@code md-dark} for {@link #Light}
     */
    @Override
    public String toString() {
        return value;
    }
}
