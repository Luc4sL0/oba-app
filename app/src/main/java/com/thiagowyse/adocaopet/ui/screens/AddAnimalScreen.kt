package com.thiagowyse.adocaopet.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAnimalScreen(navController: NavController) {

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var nome by remember { mutableStateOf("") }
    var especie by remember { mutableStateOf("") }
    var porte by remember { mutableStateOf("") }
    var sexo by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Cadastrar Animal") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // PREVIEW DA IMAGEM VIA URL
            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .roundedBox(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }

            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("URL da imagem") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                label = { Text("Nome do animal") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            SelectableField("Espécie", especie, listOf("Cachorro", "Gato")) { especie = it }
            SelectableField("Porte", porte, listOf("Pequeno", "Médio", "Grande")) { porte = it }
            SelectableField("Sexo", sexo, listOf("Macho", "Fêmea")) { sexo = it }

            // ➕ NOVO CAMPO DESCRIÇÃO
            OutlinedTextField(
                value = descricao,
                onValueChange = { descricao = it },
                label = { Text("Descrição do animal") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                maxLines = 4
            )

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading &&
                        imageUrl.isNotBlank() &&
                        nome.isNotBlank() &&
                        especie.isNotBlank() &&
                        porte.isNotBlank() &&
                        sexo.isNotBlank() &&
                        descricao.isNotBlank(),
                onClick = {
                    isLoading = true
                    saveAnimal(
                        imageUrl.trim(),
                        nome.trim(),
                        especie.trim(),
                        porte.trim(),
                        sexo.trim(),
                        descricao.trim(),
                        snackbarHostState,
                        navController,
                        scope
                    ) {
                        isLoading = false
                    }
                }
            ) {
                if (isLoading)
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                else
                    Text("Salvar")
            }
        }
    }
}

// EXTENSÃO PARA DEIXAR BOX ARREDONDADO
fun Modifier.roundedBox() =
    this.clip(RoundedCornerShape(20.dp))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectableField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun saveAnimal(
    imageUrl: String,
    nome: String,
    especie: String,
    porte: String,
    sexo: String,
    descricao: String,
    snackbar: SnackbarHostState,
    navController: NavController,
    scope: CoroutineScope,
    onFinish: () -> Unit
) {

    val animal = mapOf(
        "nome" to nome,
        "especie" to especie,
        "porte" to porte,
        "sexo" to sexo,
        "imageUrl" to imageUrl,
        "descricao" to descricao
    )

    FirebaseFirestore.getInstance().collection("animais")
        .add(animal)
        .addOnSuccessListener {
            scope.launch { snackbar.showSnackbar("Animal cadastrado!") }
            navController.popBackStack()
            onFinish()
        }
        .addOnFailureListener {
            scope.launch { snackbar.showSnackbar("Erro ao salvar no Firestore.") }
            onFinish()
        }
}
