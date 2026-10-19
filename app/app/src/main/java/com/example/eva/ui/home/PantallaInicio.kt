package com.example.eva.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.ui.theme.*
import com.example.eva.viewmodel.EducacionViewModel
import com.example.eva.viewmodel.RegistroDiarioViewModel
import java.util.Calendar

@Composable
fun EncabezadoLogoEva() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                id = com.example.eva.R.drawable.logo_eva
            ),
            contentDescription = "Logo",
            modifier = Modifier
                .height(50.dp)
                .padding(end = 8.dp)
        )

        Text(
            text = "EVA",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MoradoCiclo
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HudPrincipal(
    viewModel: RegistroDiarioViewModel,
    educacionViewModel: EducacionViewModel,
    onIrARegistro: () -> Unit,
    onIrACalendario: () -> Unit,
    onIrAEstadisticas: () -> Unit,
    onIrAGaleria: () -> Unit,
    onIrAQueEsEva: () -> Unit,
    onIrACiclo: () -> Unit,
    esAdministrador: Boolean,
    onIrAAdministrarEducacion: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val registros by viewModel.listaRegistros.collectAsState()
    var tabSeleccionado by remember { mutableStateOf(0) }

    val cal = Calendar.getInstance()
    val fechaHoy = String.format(
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )

    val registroHoy = remember(registros) {
        registros.find { it.fecha == fechaHoy }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { EncabezadoLogoEva() },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.Default.Logout, contentDescription = "Cerrar sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FondoLavanda
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = tabSeleccionado == 0,
                    onClick = { tabSeleccionado = 0 },
                    icon = {
                        Icon(Icons.Default.Home, contentDescription = "Inicio")
                    },
                    label = { Text("Inicio") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onIrACalendario,
                    icon = {
                        Icon(Icons.Default.DateRange, contentDescription = "Calendario")
                    },
                    label = { Text("Calendario") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onIrAEstadisticas,
                    icon = {
                        Icon(Icons.Default.Info, contentDescription = "Progreso")
                    },
                    label = { Text("Progreso") }
                )

                NavigationBarItem(
                    selected = tabSeleccionado == 1,
                    onClick = { tabSeleccionado = 1 },
                    icon = {
                        Icon(Icons.Default.Star, contentDescription = "Educación")
                    },
                    label = { Text("Educación") }
                )
            }
        }
    ) { paddingValues ->

        AnimatedContent(
            targetState = tabSeleccionado,
            modifier = Modifier.padding(paddingValues),
            label = "TabAnimado"
        ) { tab ->

            if (tab == 0) {
                ContenidoHudDia(
                    fechaHoy = fechaHoy,
                    registroHoy = registroHoy,
                    totalRegistros = registros.size,
                    onIrARegistro = onIrARegistro,
                    onIrAGaleria = onIrAGaleria,
                    onIrAEstadisticas = onIrAEstadisticas,
                    onIrAQueEsEva = onIrAQueEsEva,
                    onIrACiclo = onIrACiclo,
                    esAdministrador = esAdministrador,
                    onIrAAdministrarEducacion = onIrAAdministrarEducacion
                )
            } else {
                SeccionEducativaAnimada(
                    viewModel = educacionViewModel,
                    esAdministrador = esAdministrador,
                    onIrAAdministrarEducacion = onIrAAdministrarEducacion
                )
            }
        }
    }
}

@Composable
fun ContenidoHudDia(
    fechaHoy: String,
    registroHoy: RegistroDiarioEntidad?,
    totalRegistros: Int,
    onIrARegistro: () -> Unit,
    onIrAGaleria: () -> Unit,
    onIrAEstadisticas: () -> Unit,
    onIrAQueEsEva: () -> Unit,
    onIrACiclo: () -> Unit,
    esAdministrador: Boolean,
    onIrAAdministrarEducacion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (esAdministrador) {
            OutlinedCard(
                onClick = onIrAAdministrarEducacion,
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.outlinedCardColors(containerColor = TarjetaLila)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = MoradoCiclo)
                    Column {
                        Text("Editar contenido educativo", fontWeight = FontWeight.Bold, color = MoradoCiclo)
                        Text("Administrar artículos de Educación", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = TarjetaRosa
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Bitácora de Hoy ($fechaHoy)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MoradoCiclo
                        )

                        Text(
                            text = if (registroHoy != null) {
                                "Estado: Día registrado ✓"
                            } else {
                                "Estado: Pendiente de registrar"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (registroHoy != null) {
                                VerdeFertil
                            } else {
                                FucsiaMy
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Icon(
                        imageVector = if (registroHoy != null) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.Edit
                        },
                        contentDescription = null,
                        tint = if (registroHoy != null) {
                            VerdeFertil
                        } else {
                            FucsiaMy
                        },
                        modifier = Modifier.size(32.dp)
                    )
                }

                AnimatedVisibility(visible = registroHoy != null) {
                    registroHoy?.let { reg ->
                        val cantFotos = if (reg.rutasFotos.isBlank()) {
                            0
                        } else {
                            reg.rutasFotos.split(",")
                                .filter { it.isNotBlank() }
                                .size
                        }

                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    "• Método/Patrón: ${reg.patronCristalizacion}",
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "• Temperatura: ${reg.temperatura} °C | Flujo: ${reg.tipoFlujo}"
                                )
                                Text("• Fotografías guardadas hoy: $cantFotos")
                            }
                        }
                    }
                }

                Button(
                    onClick = onIrARegistro,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FucsiaMy
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AddCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (registroHoy != null) {
                            "Editar Registro y Fotos de Hoy"
                        } else {
                            "Registrar Datos y Foto de Hoy"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Acceso al seguimiento del ciclo menstrual
        OutlinedCard(
            onClick = onIrACiclo,
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.outlinedCardColors(
                containerColor = TarjetaLila
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MoradoCiclo
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            "Mi ciclo menstrual",
                            fontWeight = FontWeight.Bold,
                            color = MoradoCiclo
                        )
                        Text(
                            "Guardar el inicio y consultar el día del ciclo",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "Abrir ciclo",
                    tint = FucsiaMy
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard(
                onClick = onIrAGaleria,
                modifier = Modifier.weight(1f),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color.White
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Icon(
                        Icons.Default.AccountBox,
                        contentDescription = null,
                        tint = FucsiaMy
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Evolución de Fotos", fontWeight = FontWeight.Bold)
                    Text(
                        "Comparar muestras por día",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            ElevatedCard(
                onClick = onIrAEstadisticas,
                modifier = Modifier.weight(1f),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color.White
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MoradoCiclo
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Mi Progreso", fontWeight = FontWeight.Bold)
                    Text(
                        "$totalRegistros días registrados",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        OutlinedCard(
            onClick = onIrAQueEsEva,
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.outlinedCardColors(
                containerColor = TarjetaLila
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MoradoCiclo
                    )
                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            "¿Qué es EVA?",
                            fontWeight = FontWeight.Bold,
                            color = MoradoCiclo
                        )
                        Text(
                            "Conoce cómo funciona el dispositivo y la app",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "Ir",
                    tint = FucsiaMy
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaQueEsEva(onVolver: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("¿Qué es EVA?") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Espacio reservado para la sección informativa '¿Qué es EVA?' (Para completar por el equipo).",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun SeccionEducativaAnimada(
    viewModel: EducacionViewModel,
    esAdministrador: Boolean,
    onIrAAdministrarEducacion: () -> Unit
) {
    val articulos by viewModel.articulos.collectAsState()
    var tarjetaAbierta by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Educación EVA",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (esAdministrador) {
            Button(
                onClick = onIrAAdministrarEducacion,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MoradoCiclo)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Editar contenido educativo")
            }
        }

        if (articulos.isEmpty()) {
            Text("Aún no hay artículos educativos disponibles.")
        }

        articulos.forEach { articulo ->
            val abierto = tarjetaAbierta == articulo.id
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    tarjetaAbierta = if (abierto) null else articulo.id
                },
                colors = CardDefaults.cardColors(
                    containerColor = if (abierto) TarjetaRosa else TarjetaLila
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            articulo.titulo,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (abierto) Icons.Default.KeyboardArrowUp
                            else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = FucsiaMy
                        )
                    }
                    AnimatedVisibility(visible = abierto) {
                        Text(
                            articulo.contenido,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
