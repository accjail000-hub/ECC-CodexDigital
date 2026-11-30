package pe.codexdigital.eccmobile

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CodexDigitalApp() }
    }
}

private val CodexColors = darkColorScheme(
    primary = Color(0xFF8B9DFF), background = Color(0xFF0B1020),
    surface = Color(0xFF151D31), secondary = Color(0xFF55D6BE)
)
private data class ModuleInfo(val title: String, val description: String, val status: String, val icon: ImageVector)
private data class Repository(val name: String, val privateRepo: Boolean, val description: String?, val url: String)
private val modules = listOf(
    ModuleInfo("Mis proyectos", "Conexión con GitHub y repositorios autorizados.", "Conector API disponible", Icons.Default.FolderOpen),
    ModuleInfo("Tareas de IA", "Planificar y analizar tareas de ingeniería.", "Planificador web disponible · IA por conectar", Icons.Default.Hub),
    ModuleInfo("Revisión y seguridad", "Inspeccionar cambios antes de aprobarlos.", "Panel de revisión · aprobación humana", Icons.Default.Security),
    ModuleInfo("Video Studio", "Preparar el espacio de creación audiovisual.", "Referencias y conectores en evaluación", Icons.Default.Movie)
)

@Composable
fun CodexDigitalApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selected by remember { mutableStateOf<ModuleInfo?>(null) }
    MaterialTheme(colorScheme = CodexColors) {
        Surface(Modifier.fillMaxSize(), color = CodexColors.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (selected == null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Code, null, tint = CodexColors.primary)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text("CodexDigital-Perú", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Centro de Ingeniería y Creación Digital", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202B48)), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp)) {
                            Text("Tu centro de ingeniería", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                            Text("Organiza repositorios, prepara tareas y revisa propuestas de código desde un solo espacio.", color = Color(0xFFD4D9E8))
                            Spacer(Modifier.height(10.dp))
                            Text("VERSIÓN 0.5.0 · WEB + GITHUB CONNECTOR", color = CodexColors.secondary, fontSize = 12.sp)
                        }
                    }
                    Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://ecc-codexdigital.onrender.com"))) }, modifier = Modifier.fillMaxWidth()) { Text("Abrir panel web completo ↗") }
                    Text("Módulos", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    modules.forEach { module ->
                        Card(onClick = { selected = module }, colors = CardDefaults.cardColors(containerColor = CodexColors.surface), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(module.icon, null, tint = CodexColors.primary)
                                Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(module.title, fontWeight = FontWeight.SemiBold)
                                    Text(module.description, color = Color.LightGray, fontSize = 12.sp)
                                    Text(module.status, color = CodexColors.secondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    Text("Backend desplegado en Render · conexión GitHub en modo lectura", color = Color.Gray, fontSize = 11.sp)
                } else {
                    Button(onClick = { selected = null }) { Icon(Icons.Default.ArrowBack, null); Text("  Inicio") }
                    Text(selected!!.title, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(selected!!.description, color = Color.LightGray)
                    if (selected!!.title == "Mis proyectos") GitHubProjectsPanel()
                    else Card(colors = CardDefaults.cardColors(containerColor = CodexColors.surface), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ESTADO", color = CodexColors.secondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(selected!!.status, fontWeight = FontWeight.SemiBold)
                            Text("Este módulo se habilitará en una fase posterior. No aplica cambios automáticamente.", color = Color(0xFFD4D9E8))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GitHubProjectsPanel() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var apiKey by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Introduce la APP_ACCESS_KEY configurada en Render para consultar repositorios.") }
    var repos by remember { mutableStateOf<List<Repository>>(emptyList()) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Backend: ecc-codexdigital.onrender.com", color = CodexColors.secondary, fontSize = 12.sp)
        OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, label = { Text("Clave de acceso del backend") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("La clave se usa solo durante esta sesión y no se guarda. Para producción migraremos a inicio de sesión individual.", color = Color.LightGray, fontSize = 11.sp)
        Button(enabled = !loading && apiKey.isNotBlank(), onClick = {
            loading = true
            message = "Conectando..."
            Thread {
                var connection: HttpURLConnection? = null
                try {
                    connection = (URL("https://ecc-codexdigital.onrender.com/api/repos?per_page=50").openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"; connectTimeout = 20000; readTimeout = 25000
                        setRequestProperty("Authorization", "Bearer $apiKey")
                        setRequestProperty("Accept", "application/json")
                    }
                    val code = connection.responseCode
                    val body = (if (code in 200..299) connection.inputStream else connection.errorStream).bufferedReader().use { it.readText() }
                    if (code !in 200..299) throw IllegalStateException("API respondió HTTP $code. Revisa clave y permisos.")
                    val array = JSONObject(body).getJSONArray("repositories")
                    val result = (0 until array.length()).map { i ->
                        val item = array.getJSONObject(i)
                        Repository(item.getString("full_name"), item.getBoolean("private"), item.optString("description").takeIf { it.isNotBlank() && it != "null" }, item.getString("html_url"))
                    }
                    (context as? android.app.Activity)?.runOnUiThread {
                        repos = result
                        message = "Conexión correcta · ${result.size} repositorios recibidos"
                        loading = false
                    }
                } catch (e: Exception) {
                    (context as? android.app.Activity)?.runOnUiThread { message = e.message ?: "No se pudo conectar. Comprueba internet."; loading = false }
                } finally { connection?.disconnect() }
            }.start()
        }, modifier = Modifier.fillMaxWidth()) { Text(if (loading) "Consultando GitHub..." else "Conectar y cargar repositorios") }
        Text(message, color = if (message.startsWith("Conexión correcta")) CodexColors.secondary else Color.LightGray, fontSize = 12.sp)
        repos.forEach { repo ->
            Card(colors = CardDefaults.cardColors(containerColor = CodexColors.surface), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(repo.name, fontWeight = FontWeight.SemiBold)
                    Text(if (repo.privateRepo) "Privado" else "Público", color = CodexColors.secondary, fontSize = 11.sp)
                    repo.description?.let { Text(it, color = Color.LightGray, fontSize = 12.sp) }
                    Text(repo.url, color = CodexColors.primary, fontSize = 10.sp)
                }
            }
        }
    }
}
