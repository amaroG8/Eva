
package com.example.eva.ui.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eva.viewmodel.RegistroDiarioViewModel
import java.time.LocalDate

@Composable
fun PantallaCiclo(
    viewModel: RegistroDiarioViewModel,
    onVolver: () -> Unit
) {
    val fechaGuardada by
    viewModel.fechaInicioCiclo.collectAsState()

    val mensaje by
    viewModel.mensaje.collectAsState()

    var fechaIngresada by remember(fechaGuardada) {
        mutableStateOf(fechaGuardada)
    }

    val diaCiclo = viewModel.calcularDiaDelCiclo()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Mi ciclo menstrual",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Ingresa el primer día de tu menstruación " +
                    "más reciente. Puedes registrar una fecha pasada."
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = fechaIngresada,
            onValueChange = { fechaIngresada = it },
            label = {
                Text("Fecha (AAAA-MM-DD)")
            },
            placeholder = {
                Text("2026-10-01")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.guardarFechaInicioCiclo(
                    fechaIngresada.trim()
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar fecha")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (diaCiclo != null) {
            Text(
                text = "Día del ciclo: $diaCiclo",
                style = MaterialTheme.typography.titleLarge
            )
        } else {
            Text(
                text = "Aún no has registrado la fecha de inicio."
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        mensaje?.let {
            Text(text = it)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Este cálculo cuenta los días transcurridos " +
                    "desde la fecha registrada. No predice la ovulación " +
                    "ni determina días fértiles."
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
