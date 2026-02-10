package es.iesoretania.pizzeriaexpress

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    // Función de callback para navegar pasando los datos del pedido
    onNavigateToResumen: (String, String, String, String, String) -> Unit 
) {
    // --- ESTADOS DE LA PANTALLA ---
    var nombreCliente by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    
    // Opciones de tamaño y selección actual
    val rangoTamano = listOf("Pequeña", "Mediana", "Grande")
    var tamanoSeleccionado by remember { mutableStateOf(rangoTamano[0]) }
    
    // Control del menú desplegable de masa
    var menuDesplegableExpandido by remember { mutableStateOf(false) }
    var tipoMasaseleccionada by remember { mutableStateOf("Normal") }
    
    // Estados para controlar si los ingredientes están marcados o no
    var botonJamon by remember { mutableStateOf(false) }
    var botonPeperoni by remember { mutableStateOf(false) }
    var botonChampi by remember { mutableStateOf(false) }
    var botonAceitunas by remember { mutableStateOf(false) }

    val tiposDeMasa = listOf("Fina", "Normal", "Rellena de Queso")

    Scaffold(
        topBar = {
            // Barra superior con el título de la aplicación
            TopAppBar(
                title = { Text("Pizzería Express - Nueva Orden") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize() // ocupa todo el alto y ancho de la pantalla
                .padding(paddingValues) // respeta el espacio del scaffold (topbar, etc)
                .padding(16.dp) // separa el contenido de los bordes
                .verticalScroll(rememberScrollState()), // permite hacer scroll vertical
            verticalArrangement = Arrangement.spacedBy(24.dp) // espacio entre cada elemento
        ) {
            
            // --- SECCION 1: DATOS DEL CLIENTE ---
            Card(
                modifier = Modifier.fillMaxWidth(), 
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Datos del Cliente", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = nombreCliente,
                        onValueChange = { 
                            nombreCliente = it
                            mensajeError = null // Quitamos el error al escribir
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nombre completo") },
                        isError = mensajeError != null && nombreCliente.isEmpty()
                    )
                }
            }

            // --- SECCION 2: SELECCIÓN DE TAMAÑO ---
            Card(
                modifier = Modifier.fillMaxWidth(), 
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.selectableGroup().padding(16.dp)) {
                    Text(text = "Tamaño de la Pizza", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    rangoTamano.forEach { rango ->
                        // Definimos precios locales para mostrar
                        val price = when (rango) {
                            "Pequeña" -> 5
                            "Mediana" -> 10
                            "Grande" -> 15
                            else -> 0
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tamanoSeleccionado = rango } // Hace toda la fila pulsable
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = rango == tamanoSeleccionado,
                                onClick = { tamanoSeleccionado = rango }
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(verticalArrangement = Arrangement.Center) {
                                Text(rango, style = MaterialTheme.typography.bodyLarge)
                                // Precio en pequeño debajo del nombre
                                Text(
                                    text = "$price,00€",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }

            // --- SECCION 3: TIPO DE MASA (Spinner/Dropdown) ---
            Card(
                modifier = Modifier.fillMaxWidth(), 
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Tipo de Masa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    Box {
                        OutlinedButton(
                            onClick = { menuDesplegableExpandido = true }, 
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = tipoMasaseleccionada, modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = if (menuDesplegableExpandido) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, 
                                contentDescription = null
                            )
                        }
                        DropdownMenu(
                            expanded = menuDesplegableExpandido, 
                            onDismissRequest = { menuDesplegableExpandido = false }
                        ) {
                            tiposDeMasa.forEach { tipo ->
                                DropdownMenuItem(
                                    text = { Text(tipo) }, 
                                    onClick = { 
                                        tipoMasaseleccionada = tipo
                                        menuDesplegableExpandido = false 
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // --- SECCIÓN 4: INGREDIENTES EXTRA (Botones que cambian de color) ---
            Card(
                modifier = Modifier.fillMaxWidth(), 
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Ingredientes Extra", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { botonJamon = !botonJamon }, 
                            modifier = Modifier.weight(1f),
                            // Lógica de colores dinámicos
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (botonJamon) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (botonJamon) Color.White else Color.Black
                            )
                        ) { Text("Jamón") }
                        
                        Button(
                            onClick = { botonPeperoni = !botonPeperoni }, 
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (botonPeperoni) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (botonPeperoni) Color.White else Color.Black
                            )
                        ) { Text("Peperoni") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { botonChampi = !botonChampi }, 
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (botonChampi) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (botonChampi) Color.White else Color.Black
                            )
                        ) { Text("Champi") }
                        
                        Button(
                            onClick = { botonAceitunas = !botonAceitunas }, 
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (botonAceitunas) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (botonAceitunas) Color.White else Color.Black
                            )
                        ) { Text("Aceitunas") }
                    }
                }
            }

            // --- VISUALIZACIoN DE ERROR ---
            if (mensajeError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = mensajeError!!,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // --- BOTÓN FINAL: VALIDACIÓN Y NAVEGACIÓN ---
            Button(
                onClick = {
                    if (nombreCliente.isBlank()) {
                        mensajeError = "Por favor, introduce tu nombre"
                    } else {
                        // Cálculo de ingredientes seleccionados
                        val numIng = (if (botonJamon) 1 else 0) + (if (botonPeperoni) 1 else 0) + 
                                     (if (botonChampi) 1 else 0) + (if (botonAceitunas) 1 else 0)
                        
                        // Cálculo del precio base
                        val base = when(tamanoSeleccionado) {
                            "Pequeña" -> 5
                            "Mediana" -> 10
                            "Grande" -> 15
                            else -> 5
                        }
                        val total = base + numIng
                        
                        // Llamada a la navegación con todos los datos calculados
                        onNavigateToResumen(nombreCliente, tipoMasaseleccionada, tamanoSeleccionado, numIng.toString(), total.toString())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Realizar Pedido")
            }
        }
    }
}
