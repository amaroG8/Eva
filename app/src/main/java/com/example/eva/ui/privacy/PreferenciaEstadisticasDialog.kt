package com.example.eva.ui.privacy

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PreferenciaEstadisticasDialog(
    decisionActual: Boolean?,
    onGuardar: (Boolean) -> Unit,
    onCerrar: () -> Unit
) {
    var quiereParticipar by remember(decisionActual) {
        mutableStateOf(decisionActual == true)
    }

    AlertDialog(
        onDismissRequest = {
            if (decisionActual != null) onCerrar()
        },

        title = {
            Text("Privacidad y estadísticas de EVA")
        },

        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Queremos crear informes globales para mejorar EVA. " +
                            "Podrías compartir más adelante recuentos resumidos " +
                            "de tus patrones de cristalización."
                )

                Text(
                    "No incluirían tu nombre, correo, fotos, notas, síntomas " +
                            "ni fechas exactas. Participar es opcional."
                )

                Text(
                    "Por ahora no se enviarán datos. Solo guardaremos " +
                            "tu preferencia en este dispositivo. Antes de activar " +
                            "los envíos solicitaremos una autorización específica.",
                    style = MaterialTheme.typography.bodySmall
                )

                if (decisionActual != null) {
                    Text(
                        "Preferencia actual: " +
                                if (decisionActual) "Participar"
                                else "No participar"
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = quiereParticipar,
                        onCheckedChange = { quiereParticipar = it }
                    )

                    Text("Me interesa participar")
                }
            }
        },

        confirmButton = {
            Button(
                onClick = { onGuardar(true) },
                enabled = quiereParticipar
            ) {
                Text("Guardar preferencia")
            }
        },

        dismissButton = {
            TextButton(
                onClick = { onGuardar(false) }
            ) {
                Text("No participar")
            }
        }
    )
}