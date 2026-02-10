package es.iesoretania.pizzeriaexpress

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import es.iesoretania.pizzeriaexpress.ui.theme.PizzeriaExpressTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaExpressTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "inicio" // Pantalla inicial, siempre se muestra primero
    ) {
        // RUTA 1: Pantalla del formulario
        // composable() define “una pantalla” dentro de la navegación
        composable("inicio") { // Esto dice: “cuando la ruta sea formulario, dibuja esto”
            PantallaInicio(
                // Pasamos una función lambda (pequeña función) para navegar al resumen
                // onNavigateToResumen se llama dentro de PantallaFormulario
                onNavigateToResumen = { nombre, masa, tamano, numeroIngredientes, precioFinal ->
                // navController.navigate() cambia de pantalla y puede pasar parámetros
                    navController.navigate(
                        "resumen/$nombre/$masa/$tamano/$numeroIngredientes/$precioFinal"
                    )
                }
            )
            // IMPORTANTE: aquí el composable se “activa” cuando estamos en la ruta formulario
            // PantallaFormulario() es otro Composable distinto, que dibuja los inputs y botones
        }
        // RUTA 2: Pantalla de resumen con parámetros dinámicos
        composable("resumen/{nombre}/{masa}/{tamano}/{numeroIngredientes}/{precioFinal}") { backStackEntry ->
            // backStackEntry contiene los valores de los parámetros pasados en la navegación
            val nombre = backStackEntry.arguments?.getString("nombre") ?: ""
            val masa = backStackEntry.arguments?.getString("masa") ?: "Normal"
            val tamano = backStackEntry.arguments?.getString("tamano") ?: "Mediana"
            val numeroIngredientes = backStackEntry.arguments?.getString("numeroIngredientes") ?: ""
            val precioFinal = backStackEntry.arguments?.getString("precioFinal") ?: ""

            // Llamamos a PantallaResumen(), otro Composable distinto
            PantallaResumen(
                nombre = nombre,
                masa = masa,
                tamano = tamano,
                numeroIngredientes = numeroIngredientes,
                precioFinal = precioFinal,
                onVolver = {
                // Cuando se pulsa volver, usamos popBackStack() para ir a la pantalla anterior
                    navController.popBackStack()
                    // ojo: popBackStack() no necesita especificar a qué pantalla ir,
                    // automáticamente vuelve a la anterior en el stack
                }
            )
        }
    }
}