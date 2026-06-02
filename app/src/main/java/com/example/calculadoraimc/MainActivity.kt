package com.example.calculadoraimc

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculadoraIMCApp()
        }
    }
}

@Composable
fun CalculadoraIMCApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "inicio"
    ) {
        composable("inicio") {
            PantallaIngreso(
                onCalcular = { nombre, imc ->
                    val nombreSeguro = Uri.encode(nombre)

                    // Navegacion enviando el nombre y el IMC como parametros
                    navController.navigate("resultado/$nombreSeguro/$imc")
                }
            )
        }

        composable(
            route = "resultado/{nombre}/{imc}",
            arguments = listOf(
                navArgument("nombre") { type = NavType.StringType },
                navArgument("imc") { type = NavType.FloatType }
            )
        ) { backStackEntry ->

            val nombre = backStackEntry.arguments?.getString("nombre") ?: "Usuario"
            val imc = backStackEntry.arguments?.getFloat("imc") ?: 0f

            PantallaResultado(
                nombre = nombre,
                imc = imc,
                onVolver = {
                    navController.popBackStack("inicio", inclusive = false)
                }
            )
        }
    }
}

@Composable
fun PantallaIngreso(
    onCalcular: (String, Float) -> Unit
) {
    // Estados para guardar los datos ingresados por el usuario
    var nombre by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }
    var mostrarError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Calculadora de IMC",
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        TextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        TextField(
            value = peso,
            onValueChange = { peso = it },
            label = { Text("Peso en kg") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        TextField(
            value = altura,
            onValueChange = { altura = it },
            label = { Text("Altura en metros") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (mostrarError) {
            Text(
                text = "Por favor, ingresa valores válidos",
                color = Color.Red
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                val pesoNumero = peso.toFloatOrNull()
                val alturaNumero = altura.toFloatOrNull()

                // Validacion para permitir solo valores numericos mayores a cero

                if (pesoNumero != null && alturaNumero != null && pesoNumero > 0 && alturaNumero > 0) {
                    val imc = pesoNumero / (alturaNumero * alturaNumero)

                    val nombreFinal = if (nombre.isBlank()) {
                        "Usuario"
                    } else {
                        nombre
                    }

                    mostrarError = false

                    nombre = ""
                    peso = ""
                    altura = ""

                    onCalcular(nombreFinal, imc)
                } else {
                    mostrarError = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular")
        }
    }
}

@Composable
fun PantallaResultado(
    nombre: String,
    imc: Float,
    onVolver: () -> Unit
) {
    val categoria: String
    val colorCategoria: Color

    // Clasificacion del IMC y color segun la categoria
    when {
        imc < 18.5 -> {
            categoria = "Bajo peso"
            colorCategoria = Color.Red
        }

        imc >= 18.5 && imc <= 24.9 -> {
            categoria = "Peso normal"
            colorCategoria = Color.Green
        }

        imc >= 25.0 && imc <= 29.9 -> {
            categoria = "Sobrepeso"
            colorCategoria = Color(0xFFFF9800)
        }

        else -> {
            categoria = "Obesidad"
            colorCategoria = Color.Red
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Hola $nombre, tu resultado es:",
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "IMC: %.1f".format(imc),
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = categoria,
            color = colorCategoria,
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}