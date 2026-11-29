package org.ergoplatform.mosaik

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.GlobalScope
import okhttp3.OkHttpClient
import org.ergoplatform.mosaik.model.MosaikContext
import org.ergoplatform.mosaik.model.actions.BackendRequestAction
import org.ergoplatform.mosaik.model.actions.ErgoAuthAction
import org.ergoplatform.mosaik.model.actions.ErgoPayAction
import java.io.File
import java.util.*
import kotlin.system.exitProcess

/**
 * Renders a Mosaik app to PNG files without a window, for app developers to check their
 * screens and for comparing how an app looks to executors of different Mosaik versions.
 *
 *     gradlew :desktop-demo:preview --args="http://localhost:8080/app out.png --dark --mosaik 2"
 *
 * Options:
 *     --width n, --height n   size of the view in dp (default 412 x 915, a phone)
 *     --scale f               pixels per dp (default 2)
 *     --dark                  dark theme
 *     --mosaik n              Mosaik version reported to the app (default: this library's)
 *     --app-version s         wallet app version reported to the app (default 2.6.0)
 *     --inline                no dialog for lists to choose from, they open in place
 *     --click x,y             click at this position in dp, in the order given. Each click
 *                             writes a further file out-1.png, out-2.png, ...
 *     --type text             type into the focused text field
 *     --action url            run a backend request to this url, as a button of the app would
 *     --wait seconds          wait, for content that updates itself
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main(args: Array<String>) {
    val positional = ArrayList<String>()
    val steps = ArrayList<Pair<String, String>>()
    var width = 412
    var height = 915
    var scale = 2f
    var dark = false
    var inline = false
    var mosaikVersion = MosaikContext.LIBRARY_MOSAIK_VERSION
    var appVersion = "2.6.0"

    var i = 0
    while (i < args.size) {
        when (val arg = args[i]) {
            "--width" -> width = args[++i].toInt()
            "--height" -> height = args[++i].toInt()
            "--scale" -> scale = args[++i].toFloat()
            "--mosaik" -> mosaikVersion = args[++i].toInt()
            "--app-version" -> appVersion = args[++i]
            "--dark" -> dark = true
            "--inline" -> inline = true
            "--click", "--type", "--action", "--wait" -> steps.add(Pair(arg, args[++i]))
            else -> positional.add(arg)
        }
        i++
    }
    if (positional.size != 2) {
        System.err.println("usage: preview <app url> <out.png> [options], see Preview.kt")
        exitProcess(2)
    }
    val url = positional[0]
    val outFile = File(positional[1])

    MosaikLogger.logger = MosaikLogger.DefaultLogger
    MosaikComposeConfig.convertByteArrayToImageBitmap = DesktopImageLoader::loadAndScaleImage
    MosaikComposeConfig.DropDownMenu = { expanded, dismiss, modifier, content ->
        DropdownMenu(expanded = expanded, onDismissRequest = dismiss, modifier = modifier, content = content)
    }
    MosaikComposeConfig.DropDownItem = { onClick, content ->
        DropdownMenuItem(onClick = onClick, content = content)
    }
    if (dark) MosaikStyleConfig.apply {
        defaultLabelColor = Color.White.copy(alpha = 0.87f)
        secondaryButtonColor = Color.White.copy(alpha = 0.87f)
        secondaryButtonTextColor = Color.Black
        textFieldBackgroundColor = Color.Transparent
    } else MosaikStyleConfig.apply {
        secondaryLabelColor = Color(0xff757575)
    }
    MosaikStyleConfig.cardShapeRadius = 8.dp

    // the dialog for lists to choose from is drawn into the same image
    val chooser = mutableStateOf<Pair<() -> Unit, @androidx.compose.runtime.Composable () -> Unit>?>(null)
    if (!inline) MosaikComposeConfig.ChooserDialog = { dismiss, content ->
        chooser.value = Pair(dismiss, content)
        androidx.compose.runtime.DisposableEffect(Unit) { onDispose { chooser.value = null } }
    }

    val mosaikContext = MosaikContext(
        mosaikVersion, UUID.randomUUID().toString(), "en", "preview", appVersion,
        MosaikContext.Platform.PHONE, 0
    )
    val backendConnector = OkHttpBackendConnector(OkHttpClient.Builder(), { mosaikContext })

    val runtime = object : MosaikRuntime(backendConnector) {
        override val coroutineScope: CoroutineScope get() = GlobalScope
        override suspend fun runOnMainThread(method: () -> Unit) = method()
        override fun showDialog(dialog: MosaikDialog) = println("DIALOG: ${dialog.message}")
        override fun pasteToClipboard(text: String) = println("CLIPBOARD: $text")
        override fun onAddressLongPress(address: String) {}
        override fun runErgoPayAction(action: ErgoPayAction) = println("ERGOPAY: ${action.url}")
        override fun runErgoAuthAction(action: ErgoAuthAction) = println("ERGOAUTH: ${action.url}")
        override fun openBrowser(url: String) = println("BROWSER: $url")
        override val fiatRate: Double? = null
        override fun convertErgToFiat(nanoErg: Long, formatted: Boolean): String? = null
        override var preferFiatInput: Boolean = false
        override fun isErgoAddressValid(ergoAddress: String) = ergoAddress.startsWith('9')
        override suspend fun getErgoAddressLabel(ergoAddress: String): String? = null
        override fun getErgoWalletLabel(firstAddress: String): String? = null
        override fun formatString(string: StringConstant, values: String?): String = when (string) {
            StringConstant.ChooseAddress -> "Choose an address..."
            StringConstant.PleaseChoose -> "Please choose an option"
            StringConstant.ChooseWallet -> "Choose a wallet..."
        }

        override fun showErgoAddressChooser(valueId: String) = println("ADDRESS CHOOSER: $valueId")
        override fun showErgoWalletChooser(valueId: String) = println("WALLET CHOOSER: $valueId")
        override fun scanQrCode(actionId: String) {}
        override fun runTokenInformationAction(tokenId: String) = println("TOKEN INFO: $tokenId")
    }

    val scene = ImageComposeScene((width * scale).toInt(), (height * scale).toInt(), Density(scale)) {
        MaterialTheme(colors = if (dark) darkColors() else lightColors()) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colors.background) {
                Box {
                    MosaikViewTree(runtime.viewTree, Modifier.fillMaxSize())
                    chooser.value?.let { (dismiss, content) ->
                        Box(
                            Modifier.fillMaxSize().background(Color.Black.copy(alpha = .5f))
                                .clickable(remember { MutableInteractionSource() }, null) { dismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                Modifier.padding(24.dp)
                                    .clickable(remember { MutableInteractionSource() }, null) {},
                                shape = RoundedCornerShape(8.dp), elevation = 8.dp
                            ) { content() }
                        }
                    }
                }
            }
        }
    }

    var nanoTime = 0L
    fun settle(ms: Long) {
        // the app, lazy contents and images arrive on other threads
        val until = System.currentTimeMillis() + ms
        var idleSince = System.currentTimeMillis()
        while (System.currentTimeMillis() < until) {
            scene.render(nanoTime)
            nanoTime += 50_000_000L
            Thread.sleep(50)
            if (runtime.viewTree.uiLocked || runtime.viewTree.content == null)
                idleSince = System.currentTimeMillis()
            else if (System.currentTimeMillis() - idleSince > 2500) break
        }
    }

    fun write(file: File) {
        val data = scene.render(nanoTime).encodeToData() ?: error("could not encode image")
        file.writeBytes(data.bytes)
        println("WROTE: ${file.path}")
    }

    runtime.loadMosaikApp(url)
    settle(30000)
    if (runtime.viewTree.content == null) {
        System.err.println("The app did not load.")
        exitProcess(1)
    }
    write(outFile)

    steps.forEachIndexed { index, (kind, value) ->
        if (kind == "--click") {
            val (x, y) = value.split(',').map { it.trim().toFloat() * scale }
            scene.sendPointerEvent(PointerEventType.Move, Offset(x, y))
            scene.sendPointerEvent(PointerEventType.Press, Offset(x, y))
            scene.sendPointerEvent(PointerEventType.Release, Offset(x, y))
        } else if (kind == "--action") {
            runtime.runAction(BackendRequestAction().apply {
                id = "preview$index"
                this.url = value
                postValues = BackendRequestAction.PostValueType.VALID
            })
        } else if (kind == "--wait") {
            val until = System.currentTimeMillis() + (value.toFloat() * 1000).toLong()
            while (System.currentTimeMillis() < until) {
                scene.render(nanoTime)
                nanoTime += 50_000_000L
                Thread.sleep(50)
            }
        } else {
            // a plain component as the event's source: the usual ones need a display
            val source = object : java.awt.Component() {}
            value.forEach { char ->
                val event = java.awt.event.KeyEvent(
                    source, java.awt.event.KeyEvent.KEY_TYPED, System.currentTimeMillis(),
                    0, java.awt.event.KeyEvent.VK_UNDEFINED, char
                )
                scene.sendKeyEvent(androidx.compose.ui.input.key.KeyEvent(event))
            }
        }
        Thread.sleep(300)
        settle(15000)
        write(File(outFile.parentFile, "${outFile.nameWithoutExtension}-${index + 1}.${outFile.extension}"))
    }

    scene.close()
    exitProcess(0)
}
