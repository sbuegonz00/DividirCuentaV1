package com.example.dividircuenta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dividircuenta.ui.theme.DividirCuentaTheme
import java.text.NumberFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DividirCuentaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    var cantidadInput by remember { mutableStateOf("") }
    var comensalesInput by remember { mutableStateOf("") }
    var sliderValue by remember { mutableStateOf(0f) }
    var tipChecked by remember { mutableStateOf(false) }

    // Estados para almacenar los resultados del cálculo
    var montoPropinaCalculada by remember { mutableStateOf(0f) }
    var montoPorPersonaCalculado by remember { mutableStateOf(0f) }

    // Función para realizar el cálculo y actualizar los estados
    fun actualizarCalculo() {
        val cantidad = cantidadInput.toFloatOrNull() ?: 0f
        val comensales = comensalesInput.toIntOrNull() ?: 0
        val porcentajePropina = if (tipChecked) sliderValue else 0f

        val (propina, porPersona) = calcularDivision(
            montoTotal = cantidad,
            numeroComensales = comensales,
            porcentajePropina = porcentajePropina
        )
        montoPropinaCalculada = propina
        montoPorPersonaCalculado = porPersona
    }

    Column(
        modifier = modifier
            .padding(16.dp) // Añade padding alrededor de la columna
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally // Centra el contenido horizontalmente
    ) {
        Text("Calculadora de Propinas", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = cantidadInput,
            onValueChange = {
                cantidadInput = it
                actualizarCalculo()
            },
            label = { Text("Monto Total de la Cuenta") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = comensalesInput,
            onValueChange = {
                comensalesInput = it
                actualizarCalculo()
            },
            label = { Text("Número de Comensales") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Incluir Propina")
            Switch(
                checked = tipChecked,
                onCheckedChange = {
                    tipChecked = it
                    actualizarCalculo()
                }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Porcentaje de Propina: ${sliderValue.toInt()}%")
        Slider(
            value = sliderValue,
            enabled = tipChecked,
            onValueChange = {
                sliderValue = it
                actualizarCalculo()
            },
            onValueChangeFinished = { // Opcional: recalcular solo cuando se suelta el slider
                // actualizarCalculo()
            },
            steps = 4, // 0, 5, 10, 15, 20, 25
            valueRange = 0f..25f,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text("Resultados:", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        // Formatear la moneda para mostrarla
        val currencyFormat = NumberFormat.getCurrencyInstance()

        Text("Total Con Propina: ${currencyFormat.format(montoPropinaCalculada)}")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Total por Persona: ${currencyFormat.format(montoPorPersonaCalculado)}")
    }
}
    private fun calcularDivision(
        montoTotal: Float,
        numeroComensales: Int,
        porcentajePropina: Float
    ): Pair<Float, Float> {
        if (montoTotal <= 0 || numeroComensales <= 0) {
            return Pair(0f, 0f)
        }

        val montoPropina = montoTotal * (1 + porcentajePropina / 100)
        val montoPorPersona =  montoPropina / numeroComensales
        return Pair(montoPropina, montoPorPersona)
    }
    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        DividirCuentaTheme {
            Greeting()
        }
    }