
package com.example.eva.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.eva.R
import com.example.eva.ui.theme.FondoLavanda
import com.example.eva.ui.theme.FucsiaMy
import com.example.eva.ui.theme.MoradoCiclo

@Composable
fun PantallaSplash() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoLavanda),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_eva),
                contentDescription = "Logo de EVA",
                modifier = Modifier.size(190.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "EVA",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MoradoCiclo
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Conoce tu cuerpo,\ncuida de ti.",
                style = MaterialTheme.typography.titleMedium,
                color = FucsiaMy,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            CircularProgressIndicator(
                color = FucsiaMy,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
