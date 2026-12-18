package com.codevanta.rootassistant

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
    val soc: String = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL.orUnknown() else "Not exposed by this Android version",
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
                        Text("ANDROID ROOT ASSISTANT", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("Multi-device compatibility workspace", color = foreground, fontSize = 12.sp)
                    }
                    TextButton(onClick = { dark = !dark }) {
                        Text(if (dark) "LIGHT" else "DARK", color = Gold)
                    }
                }
            },
            bottomBar = {
                NavigationBar {
                    listOf("Home", "Device", "Compatibility", "Safety").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Text(listOf("⌂", "▣", "✓", "盾")[index]) },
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
                        item { InfoCard("Root status", "Not verified yet. Use the Device tab to run an optional, user-approved root check.") }
                        item { InfoCard("Multi-brand design", "The app is being structured for Samsung, Google Pixel, Xiaomi, OnePlus, Motorola, Vivo, Oppo, Realme and other Android devices. Each model still needs its own verified compatibility record.") }
                        item { InfoCard("Important limitation", "A normal Android app cannot silently unlock a locked bootloader or write protected boot partitions. Supported devices may require an OEM unlock process and a computer with official platform-tools.") }
                        item { InfoCard("First target", "Vivo V30 is the first device profile to validate. We will not label it rootable until its exact model, firmware and bootloader-unlock path are confirmed.") }
                    }
                    1 -> {
                        item { Text("Device diagnostics", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        item { InfoCard("Phone", "${device.manufacturer} • ${device.brand} • ${device.model}") }
                        item { InfoCard("Build identifiers", "Device: ${device.device}\nProduct: ${device.product}\nHardware: ${device.hardware}\nSoC: ${device.soc}") }
                        item { InfoCard("Android / security", "Android ${device.android} (API ${device.sdk})\nSecurity patch: ${device.securityPatch}") }
                        item { InfoCard("Build fingerprint", device.fingerprint) }
                        item {
                            Button(
                                onClick = { copyToClipboard(context, "Android device report", device.report()) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("COPY DEVICE REPORT") }
                        }
                        item { RootCheckCard() }
                        item { InfoCard("Share the report", "Copy this report and share it with the project developer to create an accurate device profile. It contains device/build identifiers; review it before sharing publicly.") }
                    }
                    2 -> {
                        item { Text("Compatibility checker", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        item { InfoCard("Current result", "NOT VERIFIED — this app does not yet have a signed, tested rooting profile for this exact device/build.") }
                        item { InfoCard("What must be verified", "1. Exact model and regional variant\n2. Bootloader unlock policy\n3. Firmware build and matching boot/init_boot image\n4. Partition layout and A/B slot behavior\n5. A tested recovery path") }
                        item { InfoCard("No unsafe guesses", "The app will not download or flash a boot image based only on a marketing name such as “V30”. Similar phone names can have different hardware and firmware.") }
                        item { InfoCard("Supported workflow", "When a device has a verified method, the app can prepare the exact files and walk through the supported Magisk installation workflow. Flashing remains a deliberate, confirmed action.") }
                    }
                    else -> {
                        item { Text("Safety center", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        listOf(
                            "Back up personal data before any bootloader unlock.",
                            "Bootloader unlocking commonly performs a factory reset.",
                            "Use firmware only for the exact model, region and installed build.",
                            "Keep the original boot/init_boot image and a recovery package.",
                            "Never flash files from an unverified source.",
                            "Do not proceed if the bootloader unlock option is unavailable or the method is unclear.",
                            "Rooting can affect warranty, banking apps, DRM and device security."
                        ).forEachIndexed { index, text ->
                            item { InfoCard("Safety rule ${index + 1}", text) }
                        }
                        item { InfoCard("Official project references", "Magisk: github.com/topjohnwu/Magisk\nAndroid platform-tools: developer.android.com/tools/releases/platform-tools\nAndroid bootloader documentation: source.android.com/docs/core/architecture/bootloader") }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun RootCheckCard() {
    var result by remember { mutableStateOf("Not checked. This check only asks whether a working su command is already available.") }
    var checking by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Existing root check", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(result)
            Button(
                enabled = !checking,
                onClick = {
                    checking = true
                    result = "Waiting for the Android superuser permission prompt…"
                    Thread {
                        val check = try {
                            val process = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
                            val completed = process.waitFor(5, TimeUnit.SECONDS)
                            if (!completed) {
                                process.destroyForcibly()
                                "Timed out. No root result could be confirmed."
                            } else {
                                val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
                                if (process.exitValue() == 0 && output.contains("uid=0")) "ROOT ACCESS CONFIRMED: $output"
                                else "Root not confirmed. su returned: ${output.ifBlank { "no output" }}"
                            }
                        } catch (_: Exception) {
                            "Root not detected. This check does not install root."
                        }
                        (context as? ComponentActivity)?.runOnUiThread {
                            result = check
                            checking = false
                        } ?: run { checking = false }
                    }.start()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (checking) "CHECKING…" else "CHECK EXISTING ROOT") }
            Text("This is a read-only check. It does not exploit the device, unlock the bootloader or flash partitions.", style = MaterialTheme.typography.bodySmall)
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
