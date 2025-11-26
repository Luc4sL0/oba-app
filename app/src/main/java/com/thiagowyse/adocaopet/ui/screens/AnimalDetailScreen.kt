package com.thiagowyse.adocaopet.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalDetailScreen(navController: NavController, animalId: String) {

    var animal by remember { mutableStateOf<Animal?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(animalId) {
        FirebaseFirestore.getInstance().collection("animais")
            .document(animalId)
            .get()
            .addOnSuccessListener { doc ->
                animal = doc.toObject(Animal::class.java)
                loading = false
            }
            .addOnFailureListener {
                Log.e("Detail", "Erro ao buscar", it)
                loading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(animal?.nome ?: "Detalhes") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            animal == null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Animal não encontrado.")
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {

                    // FOTO
                    AsyncImage(
                        model = animal!!.imageUrl,
                        contentDescription = "Foto do animal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                    )

                    // CARD PRINCIPAL DE INFORMAÇÕES
                    Card(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Text(
                                "Informações",
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Divider()

                            InfoText("Nome", animal!!.nome)
                            InfoText("Espécie", animal!!.especie)
                            InfoText("Porte", animal!!.porte)
                            InfoText("Sexo", animal!!.sexo)

                            // DESCRIÇÃO
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Descrição",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                animal!!.descricao,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoText(label: String, value: String) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
