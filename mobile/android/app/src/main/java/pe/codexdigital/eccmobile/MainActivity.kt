package pe.codexdigital.eccmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CodexDigitalApp() }
    }
}

private val CodexColors = darkColorScheme(
    primary = Color(0xFF8B9DFF),
    background = Color(0xFF0B1020),
    surface = Color(0xFF151D31),
    secondary = Color(0xFF55D6BE)
)

private data class ModuleInfo(
    val title: String,
    val description: String,
    val status: String,
    val icon: ImageVector,
    val nextStep: String
)

private val modules = listOf(
    ModuleInfo(
        "Mis proyectos", "Conexión segura con GitHub y lista de repositorios.",
        "En preparación", Icons.Default.FolderOpen,
        "Conectar una GitHub App de permisos mínimos mediante un backend seguro; después listar repositorios autorizados."
    ),
    ModuleInfo(
        "Tareas de IA", "Planificar y analizar tareas de ingeniería.",
        "Backend pendiente", Icons.Default.Hub,
        "Crear API FastAPI para recibir una tarea, generar un plan y devolver el análisis. Las claves de IA permanecerán en el servidor."
    ),
    ModuleInfo(
        "Revisión y seguridad", "Inspeccionar cambios antes de aprobarlos.",
        "Flujo de aprobación pendiente", Icons.Default.Security,
        "Mostrar diferencias de archivos, hallazgos y controles. No aplicar ni publicar cambios sin una aprobación explícita."
    ),
    ModuleInfo(
        "Video Studio", "Preparar el espacio de creación audiovisual.",
        "Integraciones por evaluar", Icons.Default.Movie,
        "Evaluar y conectar por separado MoneyPrinterTurbo, HyperFrames y OpenMontage; no ejecutar motores remotos desde el APK sin backend."
    )
)

@Composable
fun CodexDigitalApp() {
    var selectedModule by remember { mutableStateOf<ModuleInfo?>(null) }

    MaterialTheme(colorScheme = CodexColors) {
        Surface(modifier = Modifier.fillMaxSize(), color = CodexColors.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedModule == null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = CodexColors.primary)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text("CodexDigital-Perú", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Centro de Ingeniería y Creación Digital", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF202B48)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text("Tu centro de ingeniería", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Organiza repositorios, prepara tareas y revisa propuestas de código desde un solo espacio.",
                                color = Color(0xFFD4D9E8)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("VERSIÓN 0.3.0 · PROTOTIPO", color = CodexColors.secondary, fontSize = 12.sp)
                        }
                    }

                    Text("Módulos", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    modules.forEach { module ->
                        ModuleCard(module = module, onClick = { selectedModule = module })
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Estado: interfaz móvil. Las conexiones y operaciones reales se habilitarán por etapas.",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                } else {
                    Button(onClick = { selectedModule = null }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                        Text("  Volver al inicio")
                    }
                    Text(selectedModule!!.title, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(selectedModule!!.description, color = Color.LightGray)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CodexColors.surface),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ESTADO", color = CodexColors.secondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(selectedModule!!.status, fontWeight = FontWeight.SemiBold)
                            Text("Siguiente paso", fontWeight = FontWeight.SemiBold)
                            Text(selectedModule!!.nextStep, color = Color(0xFFD4D9E8))
                        }
                    }
                    Text(
                        "Esta pantalla informa el estado del módulo. No solicita tokens ni ejecuta acciones externas todavía.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(module: ModuleInfo, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = CodexColors.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(module.icon, contentDescription = null, tint = CodexColors.primary)
            Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(module.title, fontWeight = FontWeight.SemiBold)
                Text(module.description, color = Color.LightGray, fontSize = 12.sp)
                Text(module.status, color = CodexColors.secondary, fontSize = 11.sp)
            }
        }
    }
}
