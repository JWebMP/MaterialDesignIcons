package com.jwebmp.plugins.materialdesignicons;

import com.jwebmp.core.base.interfaces.ICssClassName;

/**
 * The pixel size of a {@link MaterialDesignIcon}. The class names are the ones of the original Google icon stylesheet
 * ({@code md-18}, {@code md-24}, {@code md-36}, {@code md-48}); because the {@code material-icons} npm package does not
 * ship them, {@link MaterialDesignIcon} also applies the matching inline font size.
 */
public enum MaterialDesignIconSize implements ICssClassName {
    /** 18 pixels. */
    $18,
    /** 24 pixels, the default. */
    $24,
    /** 36 pixels. */
    $36,
    /** 48 pixels. */
    $48,
    ;

    /**
     * The size in pixels.
     *
     * @return 18, 24, 36 or 48
     */
    public int getPixels() {
        return Integer.parseInt(name().substring(1));
    }

    /**
     * The CSS marker class of this size.
     *
     * @return the class name, for example {@code md-24}
     */
    @Override
    public String toString() {
        return "md-" + getPixels();
    }
}
