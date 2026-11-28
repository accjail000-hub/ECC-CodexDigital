package pe.codexdigital.eccmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ECCCodexDigitalApp() }
    }
}

private val CodexColors = darkColorScheme(
    primary = Color(0xFF8B9DFF),
    background = Color(0xFF0B1020),
    surface = Color(0xFF151D31),
    secondary = Color(0xFF55D6BE)
)

@Composable
fun ECCCodexDigitalApp() {
    MaterialTheme(colorScheme = CodexColors) {
        Surface(modifier = Modifier.fillMaxSize(), color = CodexColors.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = CodexColors.primary)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text("ECC CodexDigital", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Centro móvil de desarrollo", color = Color.LightGray, fontSize = 13.sp)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF202B48)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("¡Bienvenido, desarrollador!", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Tu espacio para organizar proyectos, revisar código y preparar tareas de desarrollo.",
                            color = Color(0xFFD4D9E8)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("VERSIÓN INICIAL · 0.1.0", color = CodexColors.secondary, fontSize = 12.sp)
                    }
                }

                Text("Módulos", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                ModuleCard(Icons.Default.FolderOpen, "Mis proyectos", "Próximamente: conexión segura con GitHub")
                ModuleCard(Icons.Default.Hub, "Tareas de IA", "Próximamente: planificación y análisis con backend")
                ModuleCard(Icons.Default.Security, "Revisión y seguridad", "Preparado para incorporar controles antes de aplicar cambios")

                Spacer(Modifier.weight(1f))
                Text(
                    "Prototipo local · No conectado todavía a GitHub ni a un modelo de IA",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ModuleCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CodexColors.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = CodexColors.primary)
            Column(Modifier.padding(start = 14.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}
