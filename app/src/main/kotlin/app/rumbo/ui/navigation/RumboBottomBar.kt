package app.rumbo.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.rumbo.R

/**
 * Barra inferior con el botón de micrófono en el centro, elevado y al alcance del pulgar.
 */
@Composable
fun RumboBottomBar(
    currentRoute: String?,
    onNavigate: (Destination) -> Unit,
    onMicClick: () -> Unit,
) {
    Box(contentAlignment = Alignment.TopCenter) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(76.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Destination.bottomBarLeft.forEach { BarItem(it, currentRoute == it.route, onNavigate) }
                Spacer(Modifier.width(80.dp))
                Destination.bottomBarRight.forEach { BarItem(it, currentRoute == it.route, onNavigate) }
            }
        }
        FloatingActionButton(
            onClick = onMicClick,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .offset(y = (-28).dp)
                .size(76.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_mic),
                contentDescription = "Hablar con el asistente",
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

@Composable
private fun BarItem(destination: Destination, selected: Boolean, onNavigate: (Destination) -> Unit) {
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(width = 68.dp, height = 56.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = { onNavigate(destination) }),
    ) {
        Icon(painterResource(destination.icon), contentDescription = null, tint = color)
        Text(destination.label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}
