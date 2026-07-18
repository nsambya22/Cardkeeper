package de.mts.cardkeeper

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil3.compose.rememberAsyncImagePainter
import de.mts.cardkeeper.data.BusinessCard
import de.mts.cardkeeper.ocr.AppContextHolder
import de.mts.cardkeeper.ui.CameraCapture
import java.io.File
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    private val viewModel: CardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppContextHolder.context = applicationContext
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                CardKeeperApp(viewModel)
            }
        }
    }
}

private enum class Screen { LIST, CAMERA, EDIT, DETAIL }

@Composable
private fun CardKeeperApp(viewModel: CardViewModel) {
    val context = LocalContext.current
    val cards by viewModel.cards.collectAsState()
    var screen by remember { mutableStateOf(Screen.LIST) }
    var editingCard by remember { mutableStateOf<BusinessCard?>(null) }
    var selectedCard by remember { mutableStateOf<BusinessCard?>(null) }
    var scanning by remember { mutableStateOf(false) }

    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) screen = Screen.CAMERA else Toast.makeText(context, "Kamerazugriff wird zum Scannen benötigt.", Toast.LENGTH_LONG).show()
    }

    val contactPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Toast.makeText(context, "Ohne Kontaktberechtigung wird die Karte nur in der App gespeichert.", Toast.LENGTH_LONG).show()
    }

    fun openCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            screen = Screen.CAMERA
        } else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    when (screen) {
        Screen.LIST -> CardListScreen(
            cards = cards,
            onScan = ::openCamera,
            onOpen = { selectedCard = it; screen = Screen.DETAIL },
            onDelete = viewModel::delete
        )
        Screen.CAMERA -> CameraCapture(
            busy = scanning,
            onBack = { screen = Screen.LIST },
            onCaptured = { file ->
                scanning = true
                viewModel.scan(file,
                    onResult = { editingCard = it; scanning = false; screen = Screen.EDIT },
                    onError = {
                        scanning = false
                        Toast.makeText(context, "Texterkennung fehlgeschlagen: ${it.message}", Toast.LENGTH_LONG).show()
                    }
                )
            }
        )
        Screen.EDIT -> editingCard?.let { card ->
            CardEditScreen(
                initial = card,
                onBack = { screen = Screen.CAMERA },
                onSave = { updated, addToContacts ->
                    val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED
                    if (addToContacts && !hasPermission) {
                        contactPermission.launch(Manifest.permission.WRITE_CONTACTS)
                        Toast.makeText(context, "Bitte danach erneut auf Speichern tippen.", Toast.LENGTH_LONG).show()
                    } else {
                        viewModel.save(updated, addToContacts,
                            onDone = { screen = Screen.LIST },
                            onError = { Toast.makeText(context, "Speichern fehlgeschlagen: ${it.message}", Toast.LENGTH_LONG).show() }
                        )
                    }
                }
            )
        }
        Screen.DETAIL -> selectedCard?.let { card ->
            CardDetailScreen(card, onBack = { screen = Screen.LIST })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardListScreen(
    cards: List<BusinessCard>,
    onScan: () -> Unit,
    onOpen: (BusinessCard) -> Unit,
    onDelete: (BusinessCard) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("CardKeeper") }) },
        floatingActionButton = { FloatingActionButton(onClick = onScan) { Icon(Icons.Default.Add, "Visitenkarte scannen") } }
    ) { padding ->
        if (cards.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Noch keine Visitenkarten gespeichert")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onScan) { Text("Erste Karte scannen") }
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(cards, key = { it.id }) { card ->
                    ElevatedCard(Modifier.fillMaxWidth().clickable { onOpen(card) }) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = rememberAsyncImagePainter(File(card.imagePath)),
                                contentDescription = null,
                                modifier = Modifier.size(72.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(card.fullName.ifBlank { "Unbekannter Kontakt" }, style = MaterialTheme.typography.titleMedium)
                                if (card.company.isNotBlank()) Text(card.company)
                                if (card.phone.isNotBlank()) Text(card.phone, style = MaterialTheme.typography.bodySmall)
                                Text(DateFormat.getDateInstance().format(Date(card.createdAt)), style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = { onDelete(card) }) { Icon(Icons.Default.Delete, "Löschen") }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardEditScreen(initial: BusinessCard, onBack: () -> Unit, onSave: (BusinessCard, Boolean) -> Unit) {
    var card by remember(initial) { mutableStateOf(initial) }
    var addToContacts by remember { mutableStateOf(true) }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Kontaktdaten prüfen") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Zurück") } })
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Image(
                    painter = rememberAsyncImagePainter(File(card.imagePath)),
                    contentDescription = "Visitenkarte",
                    modifier = Modifier.fillMaxWidth().height(190.dp),
                    contentScale = ContentScale.Fit
                )
            }
            item { EditField("Name", card.fullName) { card = card.copy(fullName = it) } }
            item { EditField("Firma", card.company) { card = card.copy(company = it) } }
            item { EditField("Position", card.jobTitle) { card = card.copy(jobTitle = it) } }
            item { EditField("Telefon", card.phone) { card = card.copy(phone = it) } }
            item { EditField("Mobil", card.mobile) { card = card.copy(mobile = it) } }
            item { EditField("E-Mail", card.email) { card = card.copy(email = it) } }
            item { EditField("Website", card.website) { card = card.copy(website = it) } }
            item { EditField("Adresse", card.address, 3) { card = card.copy(address = it) } }
            item { EditField("Notizen", card.notes, 3) { card = card.copy(notes = it) } }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = addToContacts, onCheckedChange = { addToContacts = it })
                    Text("Zusätzlich im Telefonbuch speichern")
                }
            }
            item {
                Button(onClick = { onSave(card, addToContacts) }, modifier = Modifier.fillMaxWidth(), enabled = card.fullName.isNotBlank() || card.company.isNotBlank()) {
                    Text("Speichern")
                }
            }
        }
    }
}

@Composable
private fun EditField(label: String, value: String, minLines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), minLines = minLines)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardDetailScreen(card: BusinessCard, onBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(card.fullName.ifBlank { "Visitenkarte" }) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Zurück") } })
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Card(shape = RoundedCornerShape(12.dp)) {
                    Image(painter = rememberAsyncImagePainter(File(card.imagePath)), contentDescription = null, modifier = Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Fit)
                }
            }
            item { DetailRow("Firma", card.company) }
            item { DetailRow("Position", card.jobTitle) }
            item { DetailRow("Telefon", card.phone) }
            item { DetailRow("Mobil", card.mobile) }
            item { DetailRow("E-Mail", card.email) }
            item { DetailRow("Website", card.website) }
            item { DetailRow("Adresse", card.address) }
            item { DetailRow("Telefonbuch", if (card.savedToContacts) "Gespeichert" else "Nur in der App") }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    if (value.isNotBlank()) {
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.bodyLarge)
            HorizontalDivider(Modifier.padding(top = 8.dp))
        }
    }
}
