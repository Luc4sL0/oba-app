package com.thiagowyse.adocaopet.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalListScreen(navController: NavController) {

    var allAnimals by remember { mutableStateOf<List<Animal>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedEspecie by remember { mutableStateOf<String?>(null) }

    // LISTEN FIRESTORE EM TEMPO REAL
    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance().collection("animais")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("AnimalListScreen", "Erro ao escutar Firestore", e)
                    isLoading = false
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    allAnimals = snapshots.documents.mapNotNull {
                        it.toObject(Animal::class.java)?.copy(id = it.id)
                    }
                }

                isLoading = false
            }
    }

    // FILTRO
    val filteredAnimals = remember(searchQuery, selectedEspecie, allAnimals) {
        allAnimals.filter { animal ->

            val matchesSearch =
                animal.nome.contains(searchQuery, ignoreCase = true)

            val matchesEspecie =
                selectedEspecie == null ||
                        animal.especie.equals(selectedEspecie, ignoreCase = true)

            matchesSearch && matchesEspecie
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Encontre seu Pet") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add_animal") }
            ) {
                Icon(Icons.Default.Add, "Adicionar Animal")
            }
        }
    ) { paddingValues ->

        Column(modifier = Modifier.padding(paddingValues)) {

            // 🔍 CAMPO DE BUSCA + FILTROS
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar por nome") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    FilterChip(
                        selected = selectedEspecie == "Cachorro",
                        onClick = {
                            selectedEspecie = if (selectedEspecie == "Cachorro") null else "Cachorro"
                        },
                        label = { Text("Cachorros") },
                        leadingIcon = if (selectedEspecie == "Cachorro") {
                            { Icon(Icons.Default.Check, null) }
                        } else null
                    )

                    FilterChip(
                        selected = selectedEspecie == "Gato",
                        onClick = {
                            selectedEspecie = if (selectedEspecie == "Gato") null else "Gato"
                        },
                        label = { Text("Gatos") },
                        leadingIcon = if (selectedEspecie == "Gato") {
                            { Icon(Icons.Default.Check, null) }
                        } else null
                    )
                }
            }

            // 🐾 LISTA DE ANIMAIS
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                when {
                    isLoading -> CircularProgressIndicator()

                    filteredAnimals.isEmpty() ->
                        Text("Nenhum animal encontrado.")

                    else ->
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(filteredAnimals) { animal ->
                                AnimalGridItem(
                                    animal = animal,
                                    onClick = {
                                        navController.navigate("animal_detail/${animal.id}")
                                    }
                                )
                            }
                        }
                }
            }
        }
    }
}

@Composable
fun AnimalGridItem(animal: Animal, onClick: () -> Unit) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.8f)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {

        Box(modifier = Modifier.fillMaxSize()) {

            // 🔥 AGORA CARREGA VIA URL DIRETA DO FIREBASE
            AsyncImage(
                model = animal.imageUrl,
                contentDescription = "Foto de ${animal.nome}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // GRADIENTE BONITO
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                            startY = 200f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = animal.nome,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${animal.porte} • ${animal.sexo}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}
