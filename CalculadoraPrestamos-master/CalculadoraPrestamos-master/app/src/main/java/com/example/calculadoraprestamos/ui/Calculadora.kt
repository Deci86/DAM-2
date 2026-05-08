package com.example.calculadoraprestamos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.pow

data class ResultadoCalculo(
    val cuotaMensual: Double,
    val totalPagado: Double,
    val interesTotal: Double
)

@Composable
fun Calculadora() {
    var monto by remember { mutableStateOf("") }
    var plazo by remember { mutableStateOf("") }
    var tasa by remember { mutableStateOf("") }
    var mes by remember { mutableStateOf(false) }
    var resultado by remember { mutableStateOf<ResultadoCalculo?>(null) }
    var mensajeError by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "CALCULADORA DE PRÉSTAMOS",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = monto,
            onValueChange = { monto = it },
            label = { Text("Monto del Préstamo") },
            placeholder = { Text("Ej: 5000") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = plazo,
            onValueChange = { plazo = it },
            label = { Text("Plazo del Préstamo") },
            placeholder = { Text("Ej: 5") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Calcular en: ${if (mes) "Meses" else "Años"}")
            Switch(
                checked = mes,
                onCheckedChange = { mes = it }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = tasa,
            onValueChange = { tasa = it },
            label = { Text("Tasa de Interés Anual (%)") },
            placeholder = { Text("Ej: 4.5") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                mensajeError = ""
                resultado = null

                // Validar campos vacíos
                if (monto.isBlank() || plazo.isBlank() || tasa.isBlank()) {
                    mensajeError = "Todos los campos son obligatorios"
                    return@Button
                }

                // Convertir valores
                val m = monto.toDoubleOrNull()
                val p = plazo.toIntOrNull()
                val t = tasa.toDoubleOrNull()

                // Validar conversiones
                if (m == null || p == null || t == null) {
                    mensajeError = "Los valores ingresados no son numéricos válidos"
                    return@Button
                }

                // Validar valores positivos
                if (m <= 0 || p <= 0 || t < 0) {
                    mensajeError = "El monto, plazo deben ser mayores a 0 y la tasa no puede ser negativa"
                    return@Button
                }

                // Realizar cálculo
                resultado = calcular(m, p, t, mes)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar mensajes de error
        if (mensajeError.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    mensajeError,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        // Mostrar resultados
        resultado?.let { res ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "RESULTADOS DEL CÁLCULO",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ResultadoItem("Cuota Mensual", "$ ${String.format("%.2f", res.cuotaMensual)}")
                    ResultadoItem("Monto del Préstamo", "$ ${String.format("%.2f", monto.toDouble())}")
                    ResultadoItem("Total Pagado", "$ ${String.format("%.2f", res.totalPagado)}")
                    ResultadoItem("Intereses Totales", "$ ${String.format("%.2f", res.interesTotal)}")
                }
            }
        }
    }
}

@Composable
fun ResultadoItem(label: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

fun calcular(montoInicial: Double, plazoInicial: Int, tasaInicial: Double, mesInicial: Boolean): ResultadoCalculo {
    val monto = montoInicial
    var plazo = plazoInicial
    var tasa = tasaInicial

    if (!mesInicial) {
        plazo *= 12
    }

    tasa = (tasa / 12) / 100

    val cuota = if (tasa == 0.0) {
        monto / plazo
    } else {
        val numerador = tasa * ((1 + tasa).pow(plazo))
        val denominador = ((1 + tasa).pow(plazo)) - 1
        monto * (numerador / denominador)
    }

    val totalPagado = cuota * plazo
    val interesTotal = totalPagado - monto

    return ResultadoCalculo(cuota, totalPagado, interesTotal)
}