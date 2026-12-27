package org.ergoplatform.mosaik

import androidx.compose.material.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class MosaikAccent(val primary: Color, val onPrimary: Color, val emphasis: Color = primary)

/** Optional accent for the current host view, without changing the wallet-wide theme. */
val LocalMosaikAccent = staticCompositionLocalOf<MosaikAccent?> { null }

internal val primaryLabelColor: Color
    @Composable get() = LocalMosaikAccent.current?.primary ?: MosaikStyleConfig.primaryLabelColor

internal val primaryButtonTextColor: Color
    @Composable get() = LocalMosaikAccent.current?.onPrimary ?: MosaikStyleConfig.primaryButtonTextColor

internal val textButtonTextColor: Color
    @Composable get() = LocalMosaikAccent.current?.emphasis ?: MosaikStyleConfig.textButtonTextColor

/**
 * Change members to adjust Mosaik style as needed
 */
object MosaikStyleConfig {

    var primaryLabelColor = Color(0xffff3b30)
    var secondaryLabelColor = Color(0xffBBBBBB)
    var defaultLabelColor = Color.Black

    // Mosaik 3 status colors. The defaults are readable on light and dark backgrounds.
    var successLabelColor = Color(0xff2e9e5b)
    var warningLabelColor = Color(0xffe08a00)
    var errorLabelColor = Color(0xffe0453a)
    var primaryButtonTextColor = Color.White
    var secondaryButtonTextColor = Color.White
    var secondaryButtonColor = Color.Black
    var textButtonTextColor = primaryLabelColor
    var textButtonColorDisabled = secondaryLabelColor

    /**
     * background of destructive buttons, [errorLabelColor] when not set
     */
    var destructiveButtonColor: Color? = null
    var destructiveButtonTextColor = Color.White
    var textFieldBackgroundColor = Color.White

    var cardShapeRadius = 4.dp
    var buttonShapeRadius = 4.dp
    var buttonPadding = ButtonDefaults.ContentPadding
}
