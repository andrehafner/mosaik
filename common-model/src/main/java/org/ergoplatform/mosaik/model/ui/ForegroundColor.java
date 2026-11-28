package org.ergoplatform.mosaik.model.ui;

import org.ergoplatform.mosaik.model.Since;

/**
 * Colors for text, icons and tinted cards. The executing app decides on the actual color
 * values to fit its theme.
 * <p>
 * Entries marked with {@link Since} must only be sent to executors reporting at least that
 * Mosaik version ({@link org.ergoplatform.mosaik.model.MosaikContext#mosaikVersion}): older
 * executors can't deserialize a view containing a value they don't know.
 */
public enum ForegroundColor {
    PRIMARY,
    DEFAULT,
    SECONDARY,
    /**
     * positive outcome: confirmed, received, healthy
     */
    @Since(3)
    SUCCESS,
    /**
     * needs the user's attention: high price impact, pending for a long time
     */
    @Since(3)
    WARNING,
    /**
     * failed or dangerous
     */
    @Since(3)
    ERROR
}
