package org.ergoplatform.mosaik.model.ui.text;

import org.ergoplatform.mosaik.model.Since;

/**
 * Entries marked with {@link Since} must only be sent to executors reporting at least that
 * Mosaik version: older executors can't deserialize a view containing a value they don't know.
 */
public enum LabelStyle {
    BODY1,
    BODY1BOLD,
    BODY1LINK,
    BODY2,
    BODY2BOLD,
    HEADLINE1,
    HEADLINE2,
    /**
     * small text for annotations and hints, smaller than BODY2
     */
    @Since(3)
    CAPTION,
    /**
     * fixed-width text in BODY2 size for ids, hashes and aligned numbers
     */
    @Since(3)
    MONOSPACE
}
