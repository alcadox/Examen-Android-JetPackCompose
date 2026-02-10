package es.iesoretania.pizzeriaexpress

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaResumen(
    // Parámetros recibidos desde la navegación
    nombre: String,
    masa: String,
    tamano: String,
    numeroIngredientes: String,
    precioFinal: String,
    onVolver: () -> Unit // Función para regresar a la pantalla anterior
){

    // --- CÁLCULOS DE PRECIOS ---
    val IVA = 0.21

    // Determina el precio base solo para mostrarlo en el desglose
    val precioTamano = when (tamano) {
        "Pequeña" -> 5
        "Mediana" -> 10
        "Grande" -> 15
        else -> 5
    }

    // VARIABLE DERIVADA: IVA calculado sobre el subtotal con descuento
    val importeIVA by remember {
        derivedStateOf {
            precioFinal.toDouble() * IVA
        }
    }

    // VARIABLE DERIVADA 8: TOTAL FINAL (el precio que pagará el cliente)
    val totalFinal by remember {
        derivedStateOf {
            precioFinal.toDouble() + importeIVA
        }
    }

    Scaffold(
        topBar = {
            // Barra superior con botón de navegación hacia atrás
            TopAppBar(
                title = { Text("Resumen del pedido") },
                navigationIcon = {
                    // Botón para volver atrás
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->

        Column( // layout que coloca los elementos uno debajo de otro
            modifier = Modifier
                .fillMaxSize() // ocupa todo el alto y ancho de la pantalla
                .padding(paddingValues) // respeta el espacio del scaffold (topbar, etc)
                .padding(16.dp) // separa el contenido de los bordes
                .verticalScroll(rememberScrollState()), // permite hacer scroll vertical
            verticalArrangement = Arrangement.spacedBy(24.dp) // espacio entre cada elemento
        ) {
            
            // --- BLOQUE 1: CABECERA DE CONFIRMACIÓN ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "¡Pedido Configurado!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Cliente: $nombre",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // --- BLOQUE 2: DETALLES TÉCNICOS DE LA PIZZA ---
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Detalles del Pedido",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Uso de componente personalizado para cada línea de detalle
                    DetalleItem("Tamaño: ", tamano)
                    DetalleItem("Tipo de masa: ", masa)
                    DetalleItem("Ingredientes extra: ", numeroIngredientes )

                }
            }

            // --- BLOQUE 3: DESGLOSE ECONÓMICO ---
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Desglose de Precios",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tamaño
                    FilaPresupuesto(
                        concepto = "Pizza $tamano",
                        importe = precioTamano.toDouble(),
                    )

                    // Ingredientes extra
                    FilaPresupuesto(
                        concepto = "Ingredientes extra",
                        importe = numeroIngredientes.toDouble()
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // Subtotal (Suma de pizza + ingredientes)
                    FilaPresupuesto(
                        concepto = "Subtotal",
                        importe = precioFinal.toDouble(),
                        esDestacado = true
                    )

                    // IVA
                    FilaPresupuesto(
                        concepto = "IVA (21%)",
                        importe = importeIVA
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 2.dp
                    )

                    // TOTAL FINAL DESTACADO
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL A PAGAR",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = String.format("%.2f€", totalFinal),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // --- BLOQUE 4: INFORMACIÓN ADICIONAL ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ℹ️ Información",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Tiempo estimado de preparación 20-30 minutos\n" +
                                "• El pedido se enviará a tu dirección\n" +
                                "• Puedes pagar en efectivo o tarjeta",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // --- BOTONES DE ACCIÓN ---
            Button(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(text = "Confirmar Pedido")
            }

            OutlinedButton(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(
                    text = "Modificar pedido",
                )
            }

        }
    }

}

// COMPONENTE AUXILIAR: Muestra una etiqueta y su valor alineados
@Composable
fun DetalleItem(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "$etiqueta:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(140.dp)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// COMPONENTE AUXILIAR: Muestra un concepto y un importe con formato de moneda
@SuppressLint("DefaultLocale")
@Composable
fun FilaPresupuesto(
    concepto: String,
    importe: Double,
    esDestacado: Boolean = false,
    color: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = concepto,
            style = if (esDestacado)
                MaterialTheme.typography.titleSmall
            else
                MaterialTheme.typography.bodyMedium,
            fontWeight = if (esDestacado) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = String.format("%.2f€", importe),
            style = if (esDestacado)
                MaterialTheme.typography.titleSmall
            else
                MaterialTheme.typography.bodyMedium,
            fontWeight = if (esDestacado) FontWeight.Bold else FontWeight.Normal,
            color = color
        )
    }
}
