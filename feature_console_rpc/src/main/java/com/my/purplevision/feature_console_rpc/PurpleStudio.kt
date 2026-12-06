package com.my.purplevision.feature_console_rpc


import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import com.my.purplevision.feature_custom_rpc.PurpleLivePreview
import com.my.purplevision.feature_custom_rpc.components.ImagePicker
import com.my.purplevision.data.utils.uriToFile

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
import com.my.purplevision.domain.model.rpc.RpcConfig
import com.my.purplevision.feature_rpc_base.services.*
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.preference.Prefs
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurpleStudio(
    viewModel: StudioViewModel,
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

    val purple = MaterialTheme.colorScheme.primary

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
                if (config.timestampsStart.isNotBlank())
                    System.currentTimeMillis().toString()
                else "",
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

    editor?.let { creation ->
        StudioEditor(
            config = creation.config,
            viewModel = viewModel,
            onDismiss = { editor = null },
            onSave = {
                save(creation.copy(config = it))
            }
        )
        return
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
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.surface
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

                if (creations.isEmpty()) {
                    item {
                        Text(
                            "Nenhuma criação salva. Crie sua primeira presença!"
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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioEditor(
    config: RpcConfig,
    viewModel: StudioViewModel,
    onDismiss: () -> Unit,
    onSave: (RpcConfig) -> Unit
) {
    val context = LocalContext.current

    var rpc by remember {
        mutableStateOf(config)
    }

    var picker by remember {
        mutableStateOf(0)
    }

    var uploading by remember {
        mutableStateOf(false)
    }

    var timer by remember {
        mutableStateOf(config.timestampsStart.isNotBlank() || config.name.isBlank())
    }

    val previewStart = remember {
        System.currentTimeMillis().toString()
    }

    BackHandler {
        if (!uploading) onDismiss()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Studio Editor") },
                navigationIcon = {
                    BackButton {
                        if (!uploading) onDismiss()
                    }
                },
                actions = {
                    TextButton(
                        enabled = rpc.name.isNotBlank() && !uploading,
                        onClick = {
                            onSave(
                                rpc.copy(
                                    timestampsStart =
                                        if (timer) previewStart else "",
                                    timestampsStop = ""
                                )
                            )
                        }
                    ) {
                        Text("Salvar")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            PurpleLivePreview(
                rpc = rpc.copy(
                    timestampsStart =
                        if (timer) previewStart else "",
                    timestampsStop = ""
                ),
                previewTitle = "STUDIO LIVE PREVIEW"
            )

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                StudioSection("Informações da atividade")

                StudioField("Nome da atividade", rpc.name) {
                    rpc = rpc.copy(name = it)
                }

                StudioField("Detalhes", rpc.details) {
                    rpc = rpc.copy(details = it)
                }

                StudioField("Estado", rpc.state) {
                    rpc = rpc.copy(state = it)
                }

                StudioSection("Tipo de atividade")

                StudioOptions(
                    options = listOf(
                        "Jogando" to "0",
                        "Transmitindo" to "1",
                        "Ouvindo" to "2",
                        "Assistindo" to "3",
                        "Competindo" to "5"
                    ),
                    selected = rpc.type
                ) {
                    rpc = rpc.copy(type = it)
                }

                if (rpc.type == "1") {
                    StudioField("URL da transmissão", rpc.url) {
                        rpc = rpc.copy(url = it)
                    }
                }

                StudioSection("Imagens e mídia")

                StudioField("URL da imagem principal", rpc.largeImg) {
                    rpc = rpc.copy(largeImg = it)
                }

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uploading,
                    onClick = { picker = 1 }
                ) {
                    Text("Selecionar imagem principal")
                }

                StudioField("Texto da imagem principal", rpc.largeText) {
                    rpc = rpc.copy(largeText = it)
                }

                StudioField("URL da imagem secundária", rpc.smallImg) {
                    rpc = rpc.copy(smallImg = it)
                }

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uploading,
                    onClick = { picker = 2 }
                ) {
                    Text("Selecionar imagem secundária")
                }

                StudioField("Texto da imagem secundária", rpc.smallText) {
                    rpc = rpc.copy(smallText = it)
                }

                StudioSection("Botões personalizados")

                StudioField("Nome do botão 1", rpc.button1) {
                    rpc = rpc.copy(button1 = it)
                }

                StudioField("Link do botão 1", rpc.button1link) {
                    rpc = rpc.copy(button1link = it)
                }

                StudioField("Nome do botão 2", rpc.button2) {
                    rpc = rpc.copy(button2 = it)
                }

                StudioField("Link do botão 2", rpc.button2link) {
                    rpc = rpc.copy(button2link = it)
                }

                StudioSection("Status")

                StudioOptions(
                    options = listOf(
                        "Online" to "online",
                        "Ausente" to "idle",
                        "Ocupado" to "dnd",
                        "Invisível" to "invisible"
                    ),
                    selected = rpc.status
                ) {
                    rpc = rpc.copy(status = it)
                }

                StudioSection("Plataforma")

                StudioOptions(
                    options = listOf(
                        "Padrão" to "",
                        "Android" to "android",
                        "PC" to "desktop",
                        "Xbox" to "xbox",
                        "PS4" to "ps4",
                        "PS5" to "ps5",
                        "iOS" to "ios"
                    ),
                    selected = rpc.platform
                ) {
                    rpc = rpc.copy(platform = it)
                }

                StudioSection("Temporizador")

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Tempo decorrido")
                        Text(
                            "Exibir duração da atividade",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Switch(
                        checked = timer,
                        onCheckedChange = { timer = it }
                    )
                }

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = rpc.name.isNotBlank() && !uploading,
                    onClick = {
                        onSave(
                            rpc.copy(
                                timestampsStart =
                                    if (timer) previewStart else "",
                                timestampsStop = ""
                            )
                        )
                    }
                ) {
                    Text("Salvar criação")
                }
            }
        }
    }

    ImagePicker(
        visible = picker != 0,
        onDismiss = {
            if (!uploading) picker = 0
        },
        showProgress = uploading
    ) { uri ->
        if (!uploading) {
            val target = picker
            uploading = true

            runCatching {
                context.uriToFile(uri)
            }.onSuccess { file ->

                viewModel.upload(file) { result ->
                    uploading = false

                    if (result != null) {
                        rpc = if (target == 1) {
                            rpc.copy(largeImg = result)
                        } else {
                            rpc.copy(smallImg = result)
                        }

                        picker = 0
                    } else {
                        Toast.makeText(
                            context,
                            "Falha no upload. Tente novamente.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            }.onFailure {
                uploading = false

                Toast.makeText(
                    context,
                    "Não foi possível abrir a imagem.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}

@Composable
private fun StudioSection(title: String) {
    Spacer(Modifier.height(6.dp))

    Text(
        title,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium
    )

    Divider()
}

@Composable
private fun StudioField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioOptions(
    options: List<Pair<String, String>>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (label, value) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelected(value) },
                label = { Text(label) }
            )
        }
    }
}
