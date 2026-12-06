@file:Suppress("DEPRECATION")

package com.my.purplevision.feature_settings.style

/**
 * source: https://github.com/JunkFood02/Seal
 */

import android.graphics.Color.parseColor
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import com.my.purplevision.preference.modifyDarkThemePreference
import com.my.purplevision.preference.DarkThemePreference
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.HorizontalPagerIndicator
import com.google.accompanist.pager.rememberPagerState
import com.google.android.material.color.DynamicColors
import com.my.purplevision.resources.R
import com.kyant.monet.Hct
import com.kyant.monet.LocalTonalPalettes
import com.kyant.monet.PaletteStyle
import com.kyant.monet.TonalPalettes
import com.kyant.monet.TonalPalettes.Companion.toTonalPalettes
import com.kyant.monet.a1
import com.kyant.monet.a2
import com.kyant.monet.a3
import com.kyant.monet.n2
import com.kyant.monet.toColor
import com.my.purplevision.feature_settings.style.svg.DynamicSVGImage
import com.my.purplevision.feature_settings.style.svg.PALETTE
import com.my.purplevision.preference.DEFAULT_SEED_COLOR
import com.my.purplevision.preference.Prefs
import com.my.purplevision.preference.Prefs.CUSTOM_THEME_COLOR
import com.my.purplevision.preference.modifyThemeSeedColor
import com.my.purplevision.preference.palettesMap
import com.my.purplevision.preference.switchDynamicColor
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.ui.components.SettingItem
import com.my.purplevision.ui.components.dialog.TextFieldDialog
import com.my.purplevision.ui.components.preference.PreferenceSwitch
import com.my.purplevision.ui.theme.LocalDarkTheme
import com.my.purplevision.ui.theme.LocalDynamicColorSwitch
import com.my.purplevision.ui.theme.LocalPaletteStyleIndex
import com.my.purplevision.ui.theme.LocalSeedColor
import com.my.purplevision.ui.theme.autoDark

val colorList = listOf(
    Color(DEFAULT_SEED_COLOR),
    Color.Blue,
    Hct(60.0, 100.0, 70.0).toSrgb().toColor(),
    Hct(125.0, 50.0, 60.0).toSrgb().toColor(),
    Color.Cyan,
    Color.Red,
    Color.Yellow,
    Color.Magenta
)


private data class PurpleThemeOption(
    val name: String,
    val color: Color,
    val amoled: Boolean = false
)

private val purpleThemes = listOf(
    PurpleThemeOption("Purple Original", Color(DEFAULT_SEED_COLOR)),
    PurpleThemeOption("AMOLED Black", Color(0xFFAF92F1), true),
    PurpleThemeOption("Crimson", Color(0xFFE84C61)),
    PurpleThemeOption("Ocean Blue", Color(0xFF4285F4)),
    PurpleThemeOption("Emerald", Color(0xFF22B983)),
    PurpleThemeOption("Royal Gold", Color(0xFFD4AF37)),
    PurpleThemeOption("Cyber Pink", Color(0xFFEC4899)),
    PurpleThemeOption("Ice White", Color(0xFF90CAF9))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Appearance(
    onBackPressed: () -> Unit,
    navigateToDarkTheme: () -> Unit
) {
    val seed = LocalSeedColor.current
    val dynamic = LocalDynamicColorSwitch.current
    val dark = LocalDarkTheme.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Purple Appearance") },
                navigationIcon = {
                    BackButton { onBackPressed() }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PurpleThemePreview()

            Text(
                "Temas exclusivos",
                style = MaterialTheme.typography.titleLarge
            )

            purpleThemes.chunked(2).forEach { options ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    options.forEach { option ->
                        val selected =
                            !dynamic &&
                            seed == option.color.toArgb() &&
                            dark.isHighContrastModeEnabled == option.amoled

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    if (selected) 2.dp else 0.dp,
                                    if (selected) option.color
                                    else Color.Transparent,
                                    RoundedCornerShape(20.dp)
                                ),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            onClick = {
                                switchDynamicColor(false)
                                modifyThemeSeedColor(
                                    option.color.toArgb(), 0
                                )
                                modifyDarkThemePreference(
                                    darkThemeValue = if (option.amoled)
                                        DarkThemePreference.ON
                                    else dark.darkThemeValue,
                                    isHighContrastModeEnabled = option.amoled
                                )
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (option.amoled)
                                                Color.Black
                                            else option.color
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = "Selecionado",
                                            tint = Color.White
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Text(option.name, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            Text(
                "Preferencias visuais",
                style = MaterialTheme.typography.titleLarge
            )

            if (DynamicColors.isDynamicColorAvailable()) {
                PreferenceSwitch(
                    title = "Cores dinamicas",
                    description = "Usar as cores do papel de parede",
                    icon = Icons.Outlined.Palette,
                    isChecked = dynamic,
                    onClick = { switchDynamicColor() }
                )
            }

            SettingItem(
                title = "Modo de exibicao",
                description = dark.getDarkThemeDesc(),
                icon = Icons.Outlined.DarkMode
            ) { navigateToDarkTheme() }

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    switchDynamicColor(false)
                    modifyThemeSeedColor(DEFAULT_SEED_COLOR, 0)
                    modifyDarkThemePreference(
                        darkThemeValue = DarkThemePreference.FOLLOW_SYSTEM,
                        isHighContrastModeEnabled = false
                    )
                }
            ) {
                Text("Restaurar tema original")
            }

            Text(
                "PURPLEVISION - YOUR STYLE",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun PurpleThemePreview() {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        colors.primaryContainer,
                        colors.surface
                    )
                )
            )
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "PREVIA DO TEMA",
            color = colors.primary,
            fontSize = 11.sp
        )

        Text(
            "PURPLEVISION",
            color = colors.primary,
            fontSize = 27.sp
        )

        Text(
            "Beyond your presence.",
            color = colors.onSurface
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Palette,
                    contentDescription = null,
                    tint = colors.primary
                )

                Spacer(Modifier.width(12.dp))

                Column {
                    Text("Purple Live")
                    Text(
                        "Personalize sua presenca",
                        fontSize = 12.sp
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.primary
        ) {
            Box(
                modifier = Modifier.padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Botao de demonstracao",
                    color = colors.onPrimary
                )
            }
        }
    }
}

@Composable
fun RowScope.ColorButtons(color: Color, last: Boolean = false) {
    palettesMap.forEach {
        ColorButton(color = color, index = it.key, tonalStyle = it.value, custom = it.key == 3 && last)
    }
}

@Composable
fun RowScope.ColorButton(
    modifier: Modifier = Modifier,
    color: Color = Color.Green,
    index: Int = 0,
    tonalStyle: PaletteStyle = PaletteStyle.TonalSpot,
    custom: Boolean = false
) {
    var showDialog by remember { mutableStateOf(false) }
    var customColorValue by remember { mutableStateOf(Prefs[CUSTOM_THEME_COLOR, ""]) }
    val tonalPalettes =
        if(custom)
            customColorValue.color.toTonalPalettes(tonalStyle)
        else
            color.toTonalPalettes(tonalStyle)
    val isSelect =
        !LocalDynamicColorSwitch.current && LocalSeedColor.current == color.toArgb() && LocalPaletteStyleIndex.current == index

    TextFieldDialog(visible = showDialog,
        title = stringResource(R.string.primary_color),
        icon = Icons.Outlined.Palette,
        value = customColorValue,
        placeholder = stringResource(R.string.primary_color_hint),
        onValueChange = {
            customColorValue = it
        },
        onDismissRequest = {
            showDialog = false
        },
        onConfirm = { hexString ->
                customColorValue = hexString
                switchDynamicColor(enabled = false)
                Prefs[CUSTOM_THEME_COLOR] = hexString
                modifyThemeSeedColor(customColorValue.color.toArgb(), index)
                showDialog = false
        })
    ColorButtonImpl(
        modifier = modifier,
        tonalPalettes = tonalPalettes,
        cardColor = 95.autoDark(LocalDarkTheme.current.isDarkTheme()).n2,
        isSelected = { isSelect }
    ) {
        if (custom) {
            showDialog = true
        } else {
            switchDynamicColor(enabled = false)
            modifyThemeSeedColor(color.toArgb(), index)
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RowScope.ColorButtonImpl(
    modifier: Modifier = Modifier,
    isSelected: () -> Boolean = { false },
    tonalPalettes: TonalPalettes,
    cardColor: Color,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    onClick: () -> Unit = {}
) {

    val containerSize by animateDpAsState(targetValue = if (isSelected.invoke()) 28.dp else 0.dp,
        label = "containerSizeAnimation"
    )
    val iconSize by animateDpAsState(targetValue = if (isSelected.invoke()) 16.dp else 0.dp,
        label = "iconSizeAnimation"
    )

    Surface(modifier = modifier
        .padding(4.dp)
        .sizeIn(maxHeight = 80.dp, maxWidth = 80.dp, minHeight = 64.dp, minWidth = 64.dp)
        .weight(1f, false)
        .aspectRatio(1f),
        shape = RoundedCornerShape(16.dp),
        color = cardColor,
        onClick = { onClick() }) {
        CompositionLocalProvider(LocalTonalPalettes provides tonalPalettes) {
            val color1 = 80.a1
            val color2 = 90.a2
            val color3 = 60.a3
            Box(Modifier.fillMaxSize()) {
                Box(
                    modifier = modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .drawBehind { drawCircle(color1) }
                        .align(Alignment.Center)
                ) {
                    Surface(
                        color = color2,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(24.dp)
                    ) {}
                    Surface(
                        color = color3,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                    ) {}
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .size(containerSize)
                            .drawBehind { drawCircle(containerColor) },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            modifier = Modifier
                                .size(iconSize)
                                .align(Alignment.Center),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                }
            }
        }
    }
}

val String.color
    get() = try {
        Color(parseColor(this))
    } catch (ex: Exception) {
        Color.Transparent
    }
