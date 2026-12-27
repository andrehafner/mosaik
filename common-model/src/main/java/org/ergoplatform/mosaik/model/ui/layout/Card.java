package org.ergoplatform.mosaik.model.ui.layout;

import org.ergoplatform.mosaik.model.Since;
import org.ergoplatform.mosaik.model.ui.ForegroundColor;

import java.util.Objects;

import javax.annotation.Nonnull;

/**
 * A card is a special {@link Box} grouping elements graphically
 */
@Since(0)
public class Card extends Box {
    @Nonnull
    private ForegroundColor tint = ForegroundColor.DEFAULT;
    private boolean fieldSurface;

    /**
     * Use the text-field surface color for the card and share it with its text inputs.
     */
    public boolean isFieldSurface() {
        return fieldSurface;
    }

    public void setFieldSurface(boolean fieldSurface) {
        this.fieldSurface = fieldSurface;
    }

    /**
     * see {@link #setTint(ForegroundColor)}
     */
    @Nonnull
    @Since(3)
    public ForegroundColor getTint() {
        return tint;
    }

    /**
     * Tints the card to make it a banner: its background and outline take a light shade of
     * the given color. {@link ForegroundColor#DEFAULT} is an ordinary card.
     * <p>
     * Executors older than Mosaik 3 ignore the property and show an ordinary card, so it is
     * safe to send to any executor.
     */
    @Since(3)
    public void setTint(@Nonnull ForegroundColor tint) {
        Objects.requireNonNull(tint);
        this.tint = tint;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Card card = (Card) o;
        return tint == card.tint && fieldSurface == card.fieldSurface;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), tint, fieldSurface);
    }
}
