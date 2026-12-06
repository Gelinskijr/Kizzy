package com.my.purplevision.feature_settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.my.purplevision.ui.components.PurpleExperience
import com.my.purplevision.ui.components.PurpleAudio

@Composable
fun ExperienceDialog(onDismiss: () -> Unit) {

    val purple = Color(0xFFC49AFF)
    val muted = Color(0xFFB4A8C3)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF181020),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFF322047),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(18.dp)
                ) {
                    Text(
                        "PURPLE EXPERIENCE",
                        color = purple,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Make it yours.",
                        color = muted,
                        fontSize = 14.sp
                    )
                }

                Text(
                    "AUDIO E INTERACAO",
                    color = purple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                ExperienceSwitch(
                    "Efeitos sonoros",
                    "Sons ao pressionar botoes",
                    PurpleExperience.sounds
                ) {
                    PurpleExperience.updateSounds(it)
                    PurpleAudio.click()
                }

                ExperienceSwitch(
                    "Som de inicializacao",
                    "Audio exclusivo do PurpleVision",
                    PurpleExperience.startup
                ) {
                    PurpleExperience.updateStartup(it)
                    PurpleAudio.click()
                }

                HorizontalDivider(
                    color = Color(0xFF392A4C)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Volume dos efeitos",
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        "${(PurpleExperience.volume * 100).toInt()}%",
                        color = purple
                    )
                }

                Slider(
                    value = PurpleExperience.volume,
                    onValueChange = {
                        PurpleExperience.updateVolume(it)
                    },
                    onValueChangeFinished = {
                        PurpleAudio.click()
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = purple,
                        activeTrackColor = purple,
                        inactiveTrackColor = Color(0xFF392A4C)
                    )
                )

                OutlinedButton(
                    onClick = { PurpleAudio.click() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Testar som", color = purple)
                }

                HorizontalDivider(
                    color = Color(0xFF392A4C)
                )

                ExperienceSwitch(
                    "Feedback tatil",
                    "Vibracao suave nas interacoes",
                    PurpleExperience.haptics
                ) {
                    PurpleExperience.updateHaptics(it)
                    PurpleAudio.click()
                }

                HorizontalDivider(
                    color = Color(0xFF392A4C)
                )

                Text(
                    "PURPLE MOTION ENGINE",
                    color = purple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                ExperienceSwitch(
                    "Animacoes premium",
                    "Efeito suave de pressao nos cards",
                    PurpleExperience.motion
                ) {
                    PurpleExperience.updateMotion(it)
                    PurpleAudio.click()
                }

                ExperienceSwitch(
                    "Modo desempenho",
                    "Desativa animacoes adicionais",
                    PurpleExperience.performanceMode
                ) {
                    PurpleExperience.updatePerformanceMode(it)
                    PurpleAudio.click()
                }

                TextButton(
                    onClick = {
                        PurpleExperience.reset()
                        PurpleAudio.click()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Restaurar padroes", color = muted)
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = purple,
                        contentColor = Color(0xFF181020)
                    )
                ) {
                    Text("Concluir")
                }

                Text(
                    "PURPLEVISION - EXPERIENCE SYSTEM",
                    color = muted,
                    fontSize = 10.sp,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )
            }
        }
    }
}

@Composable
private fun ExperienceSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                title,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            Text(
                description,
                color = Color(0xFFB4A8C3),
                fontSize = 12.sp
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF9259D1)
            )
        )
    }
}
