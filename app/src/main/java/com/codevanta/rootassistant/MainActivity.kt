package com.codevanta.rootassistant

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold = Color(0xFFD6AD55)
private val Dark = Color(0xFF101014)
private val Ivory = Color(0xFFF7F2E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RootApp() }
    }
}

@Composable
fun RootApp() {
    var dark by remember { mutableStateOf(true) }
    var tab by remember { mutableIntStateOf(0) }
    val bg = if (dark) Dark else Ivory
    val fg = if (dark) Ivory else Color(0xFF242126)
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary=Gold, background=Dark, surface=Color(0xFF202027), onSurface=Ivory, onBackground=Ivory) else lightColorScheme(primary=Color(0xFF9A7224), background=Ivory, surface=Color.White, onSurface=Color(0xFF242126), onBackground=Color(0xFF242126))) {
        Scaffold(containerColor=bg, topBar={
            Row(Modifier.fillMaxWidth().padding(18.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("ROOT ASSISTANT", color=Gold, fontSize=22.sp, fontWeight=FontWeight.Bold)
                    Text("Android root workflow companion", color=fg)
                }
                TextButton(onClick={dark=!dark}) { Text(if(dark) "LIGHT" else "DARK", color=Gold) }
            }
        }, bottomBar={
            NavigationBar {
                listOf("Home","Guides","Checklist","Device").forEachIndexed { i, name ->
                    NavigationBarItem(selected=tab==i,onClick={tab=i},icon={},label={Text(name)})
                }
            }
        }) { pad ->
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
                when(tab) {
                    0 -> {
                        item { Text("Root your device", color=fg, fontSize=26.sp, fontWeight=FontWeight.Bold) }
                        item { Info("Important truth", "There is no universal one-tap root method for all Android phones. Rooting depends on exact model, firmware, bootloader policy and partition layout.") }
                        item { Info("Root workflow", "Identify exact model/build; verify bootloader unlock eligibility; obtain the matching stock image; patch with official Magisk; install using a supported device-specific method; verify root.") }
                        item { Info("Current app capability", "This first build prepares the device profile and workflow. It does not yet unlock bootloaders or flash partitions.") }
                        item { Info("Safety", "Bootloader unlocking commonly erases data. Wrong images can make a phone unbootable. Never flash files for another model or firmware.") }
                    }
                    1 -> {
                        item { Text("Rooting guides", color=Gold, fontSize=24.sp, fontWeight=FontWeight.Bold) }
                        item { Info("1. Identify device", "Record exact model number, region, chipset, Android version and firmware build.") }
                        item { Info("2. Check unlock support", "Confirm the manufacturer permits unlocking for this exact variant. Some models cannot be unlocked.") }
                        item { Info("3. Back up", "Back up all files and recovery codes. Unlocking commonly factory-resets the phone.") }
                        item { Info("4. Match firmware", "Use only the boot or init_boot image from the exact installed firmware. Keep the original image.") }
                        item { Info("5. Magisk", "Follow official instructions at https://github.com/topjohnwu/Magisk.") }
                        item { Info("6. Platform tools", "Official tools: https://developer.android.com/tools/releases/platform-tools.") }
                    }
                    2 -> {
                        item { Text("Preparation checklist", color=Gold, fontSize=24.sp, fontWeight=FontWeight.Bold) }
                        listOf("Exact model and region confirmed","Firmware build confirmed","Bootloader unlock support checked","Full backup completed","Recovery codes saved","Matching firmware obtained","Original boot image saved","Device-specific guide reviewed").forEach { label ->
                            item { var checked by remember { mutableStateOf(false) }; Row { Checkbox(checked=checked,onCheckedChange={checked=it}); Text(label, color=fg, modifier=Modifier.padding(top=12.dp)) } }
                        }
                    }
                    else -> {
                        item { Text("Device profile", color=Gold, fontSize=24.sp, fontWeight=FontWeight.Bold) }
                        item { Text("Detected Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")", color=fg) }
                        item { var model by remember { mutableStateOf("") }; OutlinedTextField(model,{model=it},label={Text("Exact model number")},modifier=Modifier.fillMaxWidth()) }
                        item { var build by remember { mutableStateOf("") }; OutlinedTextField(build,{build=it},label={Text("Firmware build number")},modifier=Modifier.fillMaxWidth()) }
                        item { Info("Compatibility", "A profile alone cannot confirm root compatibility. Check official device-specific documentation.") }
                    }
                }
            }
        }
    }
}

@Composable
private fun Info(title:String, body:String) {
    Card(Modifier.fillMaxWidth().padding(vertical=6.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title,color=Gold,fontWeight=FontWeight.Bold,fontSize=17.sp)
            Spacer(Modifier.height(6.dp))
            Text(body)
        }
    }
}
