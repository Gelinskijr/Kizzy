package com.my.kizzy.feature_console_rpc

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.my.kizzy.domain.model.rpc.RpcConfig
import com.my.kizzy.feature_rpc_base.services.*
import com.my.kizzy.ui.components.BackButton
import com.my.kizzy.preference.Prefs
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

private data class StudioCreation(
    val id: String,
    val config: RpcConfig
)

private val studioJson = Json {
    ignoreUnknownKeys = true
}

private val studioTemplates = listOf(
    RpcConfig(
        name = "Distrito Roleplay",
        details = "Patrulhando Los Santos",
        state = "Em serviço",
        type = "0",
        status = "online"
    ),
    RpcConfig(
        name = "Spotify",
        details = "Curtindo minhas músicas",
        type = "2",
        status = "online"
    ),
    RpcConfig(
        name = "Netflix",
        details = "Assistindo uma série",
        type = "3",
        status = "online"
    ),
    RpcConfig(
        name = "YouTube",
        details = "Assistindo vídeos",
        type = "3",
        status = "online"
    ),
    RpcConfig(
        name = "Grand Theft Auto V",
        details = "Explorando Los Santos",
        type = "0",
        status = "online"
    ),
    RpcConfig(
        name = "Visual Studio Code",
        details = "Desenvolvendo um projeto",
        type = "0",
        status = "online"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurpleStudio(
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current

    val directory = remember {
        File(context.filesDir, "PurpleStudio")
            .apply { mkdirs() }
    }

    var creations by remember {
        mutableStateOf(
            directory.listFiles()
                .orEmpty()
                .filter { it.extension == "json" }
                .mapNotNull { file ->
                    runCatching {
                        StudioCreation(
                            file.nameWithoutExtension,
                            studioJson.decodeFromString<RpcConfig>(
                                file.readText()
                            )
                        )
                    }.getOrNull()
                }
        )
    }

    var editor by remember {
        mutableStateOf<StudioCreation?>(null)
    }

    var deleting by remember {
        mutableStateOf<StudioCreation?>(null)
    }

    var templates by remember {
        mutableStateOf(false)
    }

    val purple = Color(0xFFC69AFF)

    fun save(creation: StudioCreation) {
        runCatching {
            File(directory, "${creation.id}.json")
                .writeText(
                    studioJson.encodeToString(creation.config)
                )
        }.onSuccess {
            creations = creations.filter {
                it.id != creation.id
            } + creation

            editor = null
        }.onFailure {
            Toast.makeText(
                context,
                "Erro ao salvar criação",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun activate(config: RpcConfig) {
        val rpc = config.copy(
            timestampsStart =
                System.currentTimeMillis().toString(),
            timestampsStop = ""
        )

        val data = studioJson.encodeToString(rpc)

        context.stopService(
            Intent(context, AppDetectionService::class.java)
        )
        context.stopService(
            Intent(context, MediaRpcService::class.java)
        )
        context.stopService(
            Intent(context, ExperimentalRpc::class.java)
        )
        context.stopService(
            Intent(context, CustomRpcService::class.java)
        )

        Prefs[Prefs.LAST_RUN_CUSTOM_RPC] = data

        context.startService(
            Intent(context, CustomRpcService::class.java)
                .putExtra("RPC", data)
        )

        Toast.makeText(
            context,
            "Ativação solicitada",
            Toast.LENGTH_SHORT
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Purple Studio") },
                navigationIcon = {
                    BackButton { onBackPressed() }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF42265E),
                                    Color(0xFF191020)
                                )
                            ),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(22.dp)
                ) {
                    Text(
                        "PURPLE STUDIO",
                        color = purple,
                        fontSize = 27.sp
                    )

                    Text(
                        "Create beyond limits.",
                        color = Color(0xFFB9A6CD)
                    )

                    Spacer(Modifier.height(20.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                creations.size.toString(),
                                color = Color.White,
                                fontSize = 30.sp
                            )
                            Text(
                                "Minhas criações",
                                color = purple
                            )
                        }

                        Column(Modifier.weight(1f)) {
                            Text(
                                studioTemplates.size.toString(),
                                color = Color.White,
                                fontSize = 30.sp
                            )
                            Text(
                                "Modelos prontos",
                                color = purple
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            editor = StudioCreation(
                                UUID.randomUUID().toString(),
                                RpcConfig(
                                    status = "online",
                                    type = "0"
                                )
                            )
                        }
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Nova criação")
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !templates,
                        onClick = { templates = false },
                        label = { Text("Minha biblioteca") }
                    )

                    FilterChip(
                        selected = templates,
                        onClick = { templates = true },
                        label = { Text("Modelos") }
                    )
                }
            }

            if (templates) {
                items(studioTemplates) { config ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                config.name,
                                style = MaterialTheme
                                    .typography.titleLarge
                            )

                            Text(config.details)

                            Spacer(Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = {
                                    editor = StudioCreation(
                                        UUID.randomUUID().toString(),
                                        config
                                    )
                                }
                            ) {
                                Text("Personalizar modelo")
                            }
                        }
                    }
                }
            } else {
                if (creations.isEmpty()) {
                    item {
                        Text(
                            "Nenhuma criação salva. Crie sua primeira presença ou escolha um modelo."
                        )
                    }
                }

                items(creations, key = { it.id }) { creation ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                creation.config.name,
                                style = MaterialTheme
                                    .typography.titleLarge
                            )

                            Text(creation.config.details)
                            Text(
                                creation.config.state,
                                color = purple
                            )

                            Spacer(Modifier.height(10.dp))

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        activate(creation.config)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        null
                                    )
                                    Text("Ativar")
                                }

                                Spacer(Modifier.weight(1f))

                                IconButton(
                                    onClick = {
                                        editor = creation
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        "Editar"
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        deleting = creation
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        "Excluir"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        context.stopService(
                            Intent(
                                context,
                                CustomRpcService::class.java
                            )
                        )
                    }
                ) {
                    Text("Encerrar presença personalizada")
                }
            }
        }
    }

    editor?.let { creation ->
        StudioEditor(
            config = creation.config,
            onDismiss = { editor = null },
            onSave = {
                save(creation.copy(config = it))
            }
        )
    }

    deleting?.let { creation ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Excluir criação?") },
            text = { Text(creation.config.name) },
            confirmButton = {
                TextButton(onClick = {
                    if (File(
                        directory,
                        "${creation.id}.json"
                    ).delete()) {
                        creations = creations.filter {
                            it.id != creation.id
                        }
                    }
                    deleting = null
                }) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleting = null }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun StudioEditor(
    config: RpcConfig,
    onDismiss: () -> Unit,
    onSave: (RpcConfig) -> Unit
) {
    var rpc by remember {
        mutableStateOf(config)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Studio Editor") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 440.dp),
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ElevatedCard {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                "PRÉVIA DA PRESENÇA",
                                color = Color(0xFFB985F4),
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                rpc.name.ifBlank {
                                    "Nome da atividade"
                                }
                            )
                            Text(rpc.details)
                            Text(rpc.state)
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = rpc.name,
                        onValueChange = {
                            rpc = rpc.copy(name = it)
                        },
                        label = { Text("Nome") }
                    )
                }

                item {
                    OutlinedTextField(
                        value = rpc.details,
                        onValueChange = {
                            rpc = rpc.copy(details = it)
                        },
                        label = { Text("Detalhes") }
                    )
                }

                item {
                    OutlinedTextField(
                        value = rpc.state,
                        onValueChange = {
                            rpc = rpc.copy(state = it)
                        },
                        label = { Text("Estado") }
                    )
                }

                item {
                    OutlinedTextField(
                        value = rpc.largeImg,
                        onValueChange = {
                            rpc = rpc.copy(largeImg = it)
                        },
                        label = { Text("URL da imagem") }
                    )
                }

                item {
                    Text("Tipo de atividade")

                    listOf(
                        "Jogando" to "0",
                        "Ouvindo" to "2",
                        "Assistindo" to "3",
                        "Competindo" to "5"
                    ).forEach { (label, value) ->
                        FilterChip(
                            selected = rpc.type == value,
                            onClick = {
                                rpc = rpc.copy(type = value)
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = rpc.name.isNotBlank(),
                onClick = { onSave(rpc) }
            ) {
                Text("Salvar criação")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
