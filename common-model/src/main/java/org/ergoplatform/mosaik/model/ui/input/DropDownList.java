package org.ergoplatform.mosaik.model.ui.input;

import org.ergoplatform.mosaik.model.Since;
import org.ergoplatform.mosaik.model.ui.ViewElement;

import java.util.LinkedHashMap;
import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A dropdown list element where user can select an option from entries key/text map
 */
@Since(0)
public class DropDownList extends ViewElement implements OptionalInputElement<String> {
    @Nullable
    private String value;
    @Nullable
    private String onValueChangedAction;
    private boolean enabled = true;
    @Nonnull
    private LinkedHashMap<String, String> entries = new LinkedHashMap<>();
    private boolean mandatory = true;
    @Nullable
    private String placeholder;
    @Nonnull
    private Style style = Style.DROPDOWN;
    @Nonnull
    private LinkedHashMap<String, String> entryDetails = new LinkedHashMap<>();
    @Nonnull
    private LinkedHashMap<String, String> entryImages = new LinkedHashMap<>();
    private boolean searchable;
    private int border = 1;

    @Override
    @Nullable
    public String getValue() {
        return value;
    }

    @Override
    public void setValue(@Nullable String value) {
        this.value = value;
    }

    @Override
    @Nullable
    public String getOnValueChangedAction() {
        return onValueChangedAction;
    }

    @Override
    public void setOnValueChangedAction(@Nullable String onValueChangedAction) {
        this.onValueChangedAction = onValueChangedAction;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Nullable
    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(@Nullable String placeholder) {
        this.placeholder = placeholder;
    }

    @Nonnull
    public LinkedHashMap<String, String> getEntries() {
        return entries;
    }

    public void setEntries(@Nonnull LinkedHashMap<String, String> entries) {
        Objects.requireNonNull(entries);
        this.entries = entries;
    }

    /**
     * see {@link #setStyle(Style)}
     */
    @Nonnull
    @Since(3)
    public Style getStyle() {
        return style;
    }

    /**
     * How the choice is presented, see {@link Style}.
     * <p>
     * This and the other properties added with Mosaik 3 ({@link #setEntryDetails},
     * {@link #setEntryImages}, {@link #setSearchable}) are ignored by older executors, which
     * show a plain dropdown list of the entries. They are safe to send to any executor.
     */
    @Since(3)
    public void setStyle(@Nonnull Style style) {
        Objects.requireNonNull(style);
        this.style = style;
    }

    /**
     * see {@link #setEntryDetails(LinkedHashMap)}
     */
    @Nonnull
    @Since(3)
    public LinkedHashMap<String, String> getEntryDetails() {
        return entryDetails;
    }

    /**
     * An optional second line of text for entries, by entry key: a balance, a full name.
     * It is shown in the list the user chooses from, not on the closed element. Setting it
     * makes the element open a list to choose from instead of a dropdown menu.
     */
    @Since(3)
    public void setEntryDetails(@Nonnull LinkedHashMap<String, String> entryDetails) {
        Objects.requireNonNull(entryDetails);
        this.entryDetails = entryDetails;
    }

    /**
     * see {@link #setEntryImages(LinkedHashMap)}
     */
    @Nonnull
    @Since(3)
    public LinkedHashMap<String, String> getEntryImages() {
        return entryImages;
    }

    /**
     * An optional image for entries, by entry key: an absolute or app-relative URL, loaded
     * like an {@link org.ergoplatform.mosaik.model.ui.Image}. Use small bitmaps (png, jpg).
     * The image of the selected entry is shown on the closed element as well. Setting it
     * makes the element open a list to choose from instead of a dropdown menu.
     */
    @Since(3)
    public void setEntryImages(@Nonnull LinkedHashMap<String, String> entryImages) {
        Objects.requireNonNull(entryImages);
        this.entryImages = entryImages;
    }

    /**
     * see {@link #setSearchable(boolean)}
     */
    @Since(3)
    public boolean isSearchable() {
        return searchable;
    }

    /**
     * When set, the element opens a list to choose from with a field to filter the entries
     * by their text and details. Use it for long lists.
     */
    @Since(3)
    public void setSearchable(boolean searchable) {
        this.searchable = searchable;
    }

    /**
     * @return true if the entries are chosen from a list (with details, images or search)
     * rather than a plain dropdown menu
     */
    public boolean opensChooser() {
        return style == Style.DROPDOWN
                && (searchable || !entryDetails.isEmpty() || !entryImages.isEmpty());
    }

    @Override
    public boolean isMandatory() {
        return mandatory;
    }

    @Override
    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    /**
     * Hide the field outline with 0. The default 1 keeps the native outline. Applies to DROPDOWN only.
     */
    public int getBorder() {
        return border;
    }

    public void setBorder(int border) {
        this.border = border == 0 ? 0 : 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DropDownList that = (DropDownList) o;
        return isEnabled() == that.isEnabled() && isMandatory() == that.isMandatory() && Objects.equals(getValue(), that.getValue()) && Objects.equals(getOnValueChangedAction(), that.getOnValueChangedAction()) && getEntries().equals(that.getEntries())
                && Objects.equals(getPlaceholder(), that.getPlaceholder())
                && getBorder() == that.getBorder()
                && getStyle() == that.getStyle() && isSearchable() == that.isSearchable()
                && getEntryDetails().equals(that.getEntryDetails())
                && getEntryImages().equals(that.getEntryImages());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getValue(), getOnValueChangedAction(), isEnabled(), getEntries(), isMandatory(), getBorder(),
                getPlaceholder(), getStyle(), isSearchable(), getEntryDetails(), getEntryImages());
    }

    public enum Style {
        /**
         * a field showing the selected entry, opening the entries to choose from
         */
        DROPDOWN,
        /**
         * all entries next to each other, the selected one highlighted. For up to four
         * entries with short texts: a slippage setting, buy or sell.
         */
        SEGMENTED
    }
}
