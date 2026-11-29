package org.ergoplatform.mosaik.model.ui;

import org.ergoplatform.mosaik.model.Since;

public enum IconType {
    INFO,
    WARN,
    ERROR,
    CONFIG,
    ADD,
    EDIT,
    REFRESH,
    DELETE,
    CROSS,
    WALLET,
    SEND,
    RECEIVE,
    MORE,
    OPENLIST,
    CHEVRON_UP,
    CHEVRON_DOWN,
    COPY,
    BACK,
    FORWARD,
    SWITCH,
    QR_CODE,
    QR_SCAN,
    @Since(2)
    SEARCH,
    // The icons below need Mosaik 3. An older executor shows the ERROR icon in their place,
    // so only send them to executors reporting Mosaik version 3 or higher.
    @Since(3)
    CHECK,
    @Since(3)
    CHECK_CIRCLE,
    @Since(3)
    CLOCK,
    @Since(3)
    OPEN_EXTERNAL,
    @Since(3)
    SWAP_VERTICAL,
    @Since(3)
    LOCK,
    @Since(3)
    CHART
}
