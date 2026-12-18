package com.codevanta.rootassistant

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.TimeUnit

private val Gold = Color(0xFFD6AD55)
private val Dark = Color(0xFF101014)
private val Ivory = Color(0xFFF7F2E8)
private const val MAGISK_URL = "https://github.com/topjohnwu/Magisk/releases"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RootAssistantApp() }
    }
}

private data class DeviceSnapshot(
    val manufacturer: String = Build.MANUFACTURER.orUnknown(),
    val brand: String = Build.BRAND.orUnknown(),
    val model: String = Build.MODEL.orUnknown(),
    val device: String = Build.DEVICE.orUnknown(),
    val product: String = Build.PRODUCT.orUnknown(),
    val hardware: String = Build.HARDWARE.orUnknown(),
    val soc: String = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL.orUnknown() else "Not exposed",
    val android: String = Build.VERSION.RELEASE.orUnknown(),
    val sdk: Int = Build.VERSION.SDK_INT,
    val securityPatch: String = Build.VERSION.SECURITY_PATCH.orUnknown(),
    val fingerprint: String = Build.FINGERPRINT.orUnknown()
) {
    fun report(): String = """
        ANDROID ROOT ASSISTANT DEVICE REPORT
        Manufacturer: $manufacturer
        Brand: $brand
        Model: $model
        Device codename: $device
        Product: $product
        Hardware: $hardware
        SoC: $soc
        Android: $android (API $sdk)
        Security patch: $securityPatch
        Build fingerprint: $fingerprint
    """.trimIndent()
}

private fun String?.orUnknown(): String =
    this?.takeIf { it.isNotBlank() && it != "unknown" } ?: "Unknown"

@Composable
fun RootAssistantApp() {
    var dark by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val device = remember { DeviceSnapshot() }
    val context = LocalContext.current
    val background = if (dark) Dark else Ivory
    val foreground = if (dark) Ivory else Color(0xFF242126)
    val scheme = if (dark) {
        darkColorScheme(primary = Gold, background = Dark, surface = Color(0xFF202027), onSurface = Ivory, onBackground = Ivory)
    } else {
        lightColorScheme(primary = Color(0xFF9A7224), background = Ivory, surface = Color.White, onSurface = Color(0xFF242126), onBackground = Color(0xFF242126))
    }

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = background,
            topBar = {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("◈  ANDROID ROOT ASSISTANT", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Device tools • Magisk workflow", color = foreground, fontSize = 12.sp)
                    }
                    TextButton(onClick = { dark = !dark }) { Text(if (dark) "LIGHT" else "DARK", color = Gold) }
                }
            },
            bottomBar = {
                NavigationBar {
                    listOf("Home", "Device", "Root", "Safety").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Text(listOf("⌂", "▣", "⬡", "盾")[index]) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                when (selectedTab) {
                    0 -> {
                        item { Text("Welcome", color = foreground, fontSize = 27.sp, fontWeight = FontWeight.Bold) }
                        item { InfoCard("Detected device", "${device.manufacturer} ${device.model}\nAndroid ${device.android} • API ${device.sdk}") }
                        item { RootCheckCard() }
                        item { InfoCard("Rooting requirements", "Root is device-specific. The bootloader must support and be unlocked through the manufacturer's permitted process. A matching stock boot/init_boot image and a verified recovery route are required.") }
                        item { InfoCard("First target", "Vivo V30 remains NOT VERIFIED until the exact regional model, firmware and bootloader-unlock support are checked. Do not flash an image from another variant.") }
                    }
                    1 -> {
                        item { Text("Device diagnostics", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        item { InfoCard("Phone", "${device.manufacturer} • ${device.brand} • ${device.model}") }
                        item { InfoCard("Build identifiers", "Device: ${device.device}\nProduct: ${device.product}\nHardware: ${device.hardware}\nSoC: ${device.soc}") }
                        item { InfoCard("Android / security", "Android ${device.android} (API ${device.sdk})\nSecurity patch: ${device.securityPatch}") }
                        item { InfoCard("Build fingerprint", device.fingerprint) }
                        item { Button(onClick = { copyToClipboard(context, "Android device report", device.report()) }, modifier = Modifier.fillMaxWidth()) { Text("COPY DEVICE REPORT") } }
                    }
                    2 -> {
                        item { Text("Root / Unroot", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        item { InfoCard("Important", "This app cannot bypass a locked bootloader or silently write protected partitions. The buttons below open the official Magisk app/release page. You must use the exact boot image for your installed firmware and confirm every bootloader/fastboot operation yourself.") }
                        item {
                            val magiskInstalled = remember { isMagiskInstalled(context) }
                            Button(onClick = { openMagisk(context) }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (magiskInstalled) "OPEN INSTALLED MAGISK" else "INSTALL MAGISK APP")
                            }
                            Text(
                                if (magiskInstalled) "Magisk app is installed. Installing the app alone does NOT root the phone. Patch and install the matching boot image using a verified device-specific method."
                                else "Magisk app is not detected. Install it first; this still will not root the phone by itself.",
                                color = foreground,
                                fontSize = 12.sp
                            )
                        }
                        item { InfoCard("Root setup steps", "1. Back up your data. Bootloader unlocking usually factory-resets the phone.\n2. Confirm the exact model and firmware build.\n3. Obtain the matching stock boot.img or init_boot.img from the same firmware.\n4. Use Magisk to patch that image.\n5. Follow the verified device-specific fastboot instructions to flash the patched image.\n6. Reboot and return here to check root.") }
                        item { Divider(color = Gold.copy(alpha = 0.45f)) }
                        item { Text("Remove root", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                        item { InfoCard("Unroot safely", "Use Magisk's built-in Uninstall Magisk option and choose Complete Uninstall. If you previously modified boot/init_boot manually, restore only the exact original image for this firmware. Never flash a guessed stock image.") }
                        item {
                            OutlinedButton(onClick = { openMagisk(context) }, modifier = Modifier.fillMaxWidth()) {
                                Text("UNROOT • OPEN MAGISK UNINSTALL")
                            }
                        }
                        item { InfoCard("No automatic destructive flash", "Unrooting can cause a boot loop if the wrong stock image is restored. This app therefore does not issue blind fastboot flash or partition erase commands.") }
                    }
                    else -> {
                        item { Text("Safety center", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        listOf(
                            "Back up personal data before any bootloader unlock.",
                            "Bootloader unlocking commonly performs a factory reset.",
                            "Use firmware only for the exact model, region and installed build.",
                            "Keep the original boot/init_boot image and a recovery package.",
                            "Never flash files from an unverified source.",
                            "Stop if OEM unlocking is unavailable or the method is unclear.",
                            "Rooting can affect warranty, banking apps, DRM and device security."
                        ).forEachIndexed { index, text ->
                            item { InfoCard("Safety rule ${index + 1}", text) }
                        }
                        item { InfoCard("Official references", "Magisk: github.com/topjohnwu/Magisk\nPlatform-tools: developer.android.com/tools/releases/platform-tools\nBootloader docs: source.android.com/docs/core/architecture/bootloader") }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

private fun isMagiskInstalled(context: Context): Boolean {
    return try {
        if (Build.VERSION.SDK_INT >= 33) {
            context.packageManager.getPackageInfo(
                "com.topjohnwu.magisk",
                android.content.pm.PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo("com.topjohnwu.magisk", 0)
        }
        true
    } catch (_: Exception) {
        false
    }
}

private fun openMagisk(context: Context) {
    val launch = context.packageManager.getLaunchIntentForPackage("com.topjohnwu.magisk")
    try {
        if (launch != null) context.startActivity(launch)
        else context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(MAGISK_URL)))
    } catch (_: Exception) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(MAGISK_URL)))
    }
}

@Composable
private fun RootCheckCard() {
    var result by remember { mutableStateOf("Not checked. This checks for an existing superuser service; it does not install root.") }
    var checking by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Existing root status", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(result)
            Button(
                enabled = !checking,
                onClick = {
                    checking = true
                    result = "Waiting for superuser permission if root is already installed…"
                    Thread {
                        val check = try {
                            val process = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
                            val completed = process.waitFor(8, TimeUnit.SECONDS)
                            if (!completed) {
                                process.destroyForcibly()
                                "Timed out. Root could not be confirmed."
                            } else {
                                val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
                                if (process.exitValue() == 0 && output.contains("uid=0")) "ROOT ACCESS CONFIRMED: $output"
                                else if (output.contains("denied", ignoreCase = true)) "Root request was denied. Open Magisk and check its Superuser settings."
                                else "Magisk/su did not grant root: ${output.ifBlank { "no output" }}. Installing Magisk Manager alone does not mean root is active."
                            }
                        } catch (_: Exception) {
                            if (isMagiskInstalled(context)) "Magisk app is installed, but root is not active or su is unavailable. Installing Magisk Manager alone does not root Android."
                            else "Root not detected and Magisk app is not installed. Confirm your device's supported rooting method first."
                        }
                        (context as? ComponentActivity)?.runOnUiThread {
                            result = check
                            checking = false
                        }
                    }.start()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (checking) "CHECKING…" else "CHECK ROOT STATUS") }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun copyToClipboard(context: Context, label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
}
