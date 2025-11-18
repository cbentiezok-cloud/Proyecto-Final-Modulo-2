package com.example.rapidash

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rapidash.ui.theme.RapiDashTheme
import java.text.NumberFormat
import java.util.Locale


private val Red = Color(0xFFE53935)
private val Green = Color(0xFF4CAF50)
private val ErrorColor = Color(0xFFF44336)
private val Black = Color(0xFF1E1E1E)
private val LightGray = Color(0xFFF0F0F0)


private const val ANNUAL_INTEREST_RATE = 0.00 // 8.7% INTERÉS


data class CalculationResults(
    val cotizacion: Double,
    val cuotaInicial: Double,
    val montoFinanciado: Double,
    val descuentoAplicado: Double,
    val mensualidades: Map<Int, Double> // Map<Años, PagoMensual>
) {

    fun formatCurrency(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        return formatter.format(amount)
    }
}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RapiDashTheme {
                AppNavHost()
            }
        }
    }
}

// --- HOST DE NAVEGACIÓN ---
@Composable
fun AppNavHost(){
    val nav=rememberNavController()

    val planoUrlProject1 = "https://urbol.sistema.com.bo/modulos/uv/?mapa=&u=1"
    val planoUrlProject2 = "https://urbol.sistema.com.bo/modulos/uv/?mapa=&u=2"


    NavHost(navController= nav, startDestination="login") {

        composable(route="login"){
            PantallaLogin(
                onIngresar = {nav.navigate(route="home")},
                onRecuperar = {nav.navigate(route="recuperar")}
            )
        }

        composable(route="home"){
            PantallaHome(
                onNavigateToProject1 = { nav.navigate(route="menuProyecto1") },
                onNavigateToProject2 = { nav.navigate(route="menuProyecto2") }
            )
        }

        composable(route="recuperar") {
            PantallaRecuperar(
                onSendEmail = { nav.popBackStack() }
            )
        }

        composable(route="menuProyecto1"){
            PantallaMenuProyecto(
                title = "Menú Proyecto 1",
                onBack = { nav.popBackStack() },
                onNavigateToContacto = { nav.navigate(route="proyecto1/contacto") },
                onNavigateToCalculadora = { nav.navigate(route="proyecto1/calculadora") },
                onNavigateToPlano = { nav.navigate("plano?url=${Uri.encode(planoUrlProject1)}") }
            )
        }

        composable(route="menuProyecto2"){
            PantallaMenuProyecto(
                title = "Menú Proyecto 2",
                onBack = { nav.popBackStack() },
                onNavigateToContacto = { nav.navigate(route="proyecto2/contacto") },
                onNavigateToCalculadora = { nav.navigate(route="proyecto2/calculadora") },
                onNavigateToPlano = { nav.navigate("plano?url=${Uri.encode(planoUrlProject2)}") }
            )
        }



        composable(route="proyecto1/contacto"){ PantallaContacto(title = "P1: Ingreso de Contacto", onBack = { nav.popBackStack() }) }
        composable(route="proyecto2/contacto"){ PantallaContacto(title = "P2: Ingreso de Contacto", onBack = { nav.popBackStack() }) }

        composable(route="proyecto1/calculadora"){ PantallaCalculadora(title = "P1: Cálculo", onBack = { nav.popBackStack() }) }
        composable(route="proyecto2/calculadora"){ PantallaCalculadora(title = "P2: Cálculo", onBack = { nav.popBackStack() }) }


        composable(route = "plano?url={url}") { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""
            val url = Uri.decode(encodedUrl)
            PantallaPlano(url = url, onBack = { nav.popBackStack() })
        }
    }
}

@Preview
@Composable
fun LoginPreview(){
    PantallaRecuperar()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLogin(
    onIngresar: () -> Unit = {},
    onRecuperar: () -> Unit = {}
){

    var email by remember {mutableStateOf("")}
    var pwd by remember {mutableStateOf("")}

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text="RAPIDASH V1.0")
                }
            )
        },

        bottomBar = {
            BottomAppBar(containerColor = Black) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Powered by ING.CBENITEZ", color= Color.White)
                }
            }
        }
    ) {padding->
        Box(
            modifier= Modifier
                .fillMaxSize()
                .padding(paddingValues = padding)
                .padding(all = 24.dp)
        ){
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement= Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(LightGray),
                    contentAlignment = Alignment.Center

                ){
                    Text(
                        text = "Foto de Perfil",
                        color = Color.Black
                    )
                }

                Spacer(modifier=Modifier.height(32.dp))

                OutlinedTextField(
                    value = email,
                    label = {Text(text="Correo Electrónico")},
                    onValueChange = {textoIn -> email=textoIn},
                    modifier=Modifier.fillMaxWidth()
                )

                Spacer(modifier=Modifier.height(16.dp))

                OutlinedTextField(
                    value = pwd,
                    label = {Text(text="Contraseña")},
                    onValueChange = {textoIn -> pwd=textoIn},
                    modifier=Modifier.fillMaxWidth()
                )

                Spacer(modifier=Modifier.height(32.dp))

                Button(
                    onClick = onIngresar,
                    modifier=Modifier.fillMaxWidth()
                ) {
                    Text(text = "Iniciar Sesion")
                }

                Spacer(modifier=Modifier.height(24.dp))

                Text(
                    text = "Recuperar Contraseña",
                    modifier = Modifier.clickable{onRecuperar()},
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier=Modifier.height(24.dp))
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRecuperar(
    onSendEmail: () -> Unit = {}
){

    var email by remember {mutableStateOf("")}
    var successMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text( text="Recuperación de Contraseña")
                }
            )
        },

        bottomBar = {
            BottomAppBar(containerColor = Red) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Powered by ING.CBENITEZ", color= Color.White)
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = padding)
                .padding(horizontal = 24.dp),
            verticalArrangement= Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text(text = "Ingresa tu Correo Electrónico para recibir un enlace de recuperación.",
                modifier = Modifier
                    .padding(bottom = 32.dp)
            )

            OutlinedTextField(
                value = email,
                label = {Text(text="Correo Electrónico")},
                onValueChange = {textoIn ->
                    email=textoIn
                    successMessage = ""
                },
                modifier=Modifier.fillMaxWidth()
            )

            Spacer(modifier=Modifier.height(32.dp))

            Button(
                onClick = {
                    if(email.isNotBlank()){
                        println("EMAIL sent to: $email")
                        onSendEmail()
                    } else {
                        successMessage="Por favor ingresa un correo valido"
                    }

                },
                colors = ButtonDefaults.buttonColors(containerColor = Red),
                modifier=Modifier.fillMaxWidth()
            ) {
                Text(text="Enviar Enlace")
            }
            // Mostrar mensaje de feedback
            if (successMessage.isNotBlank()) {
                Spacer(modifier=Modifier.height(16.dp))
                Text(
                    text = successMessage,
                    color = if (successMessage.startsWith("Por favor")) ErrorColor else Green,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

        }

    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHome(
    onNavigateToProject1: () -> Unit,
    onNavigateToProject2: () -> Unit
){

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text="PROYECTOS")
                }
            )
        },

        bottomBar = {
            BottomAppBar(containerColor = Black) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Sin Sacrificio No Hay Victoria", color= Color.Yellow)
                }
            }
        }
    ) {padding->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement= Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Selecciona un Proyecto",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 48.dp)
            )


            Button(
                onClick = onNavigateToProject1,
                modifier=Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(text = "Proyecto 1")
            }

            Spacer(modifier = Modifier.height(24.dp))


            Button(
                onClick = onNavigateToProject2,
                modifier=Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(text = "Proyecto 2")
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMenuProyecto(
    title: String,
    onBack: () -> Unit,
    onNavigateToContacto: () -> Unit,
    onNavigateToCalculadora: () -> Unit,
    onNavigateToPlano: () -> Unit
){
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = title)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = Green) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Menú de Opciones", color= Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(text = "Selecciona una Opción", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 48.dp))


            Button(
                onClick = onNavigateToContacto,
                modifier=Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(text = "INGRESAR CONTACTO")
            }
            Spacer(modifier = Modifier.height(24.dp))


            Button(
                onClick = onNavigateToCalculadora,
                modifier=Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(text = "CALCULADORA")
            }
            Spacer(modifier = Modifier.height(24.dp))


            Button(
                onClick = onNavigateToPlano,
                modifier=Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(text = "PLANO")
            }
            Spacer(modifier = Modifier.height(48.dp))


            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                Text(text = "Volver a Proyectos")
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaContacto(
    title: String,
    onBack: () -> Unit
){
    var nombre by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var nota by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = Color(0xFF1976D2)) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Datos del Cliente", color= Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Ingresa los detalles del contacto", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = nombre,
                label = { Text(text = "Nombre") },
                onValueChange = { nombre = it },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = celular,
                label = { Text(text = "Celular") },
                onValueChange = { celular = it },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nota,
                label = { Text(text = "Nota (Opcional)") },
                onValueChange = { nota = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                singleLine = false
            )
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    println("Contacto Guardado: Nombre=$nombre, Celular=$celular, Nota=$nota")
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = nombre.isNotBlank() && celular.isNotBlank()
            ) {
                Text(text = "Guardar Contacto")
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCalculadora(
    title: String,
    onBack: () -> Unit
){
    var manzano by remember { mutableStateOf("") }
    var lote by remember { mutableStateOf("") }
    var descuento by remember { mutableStateOf("") }
    var cuotaInicial by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<CalculationResults?>(null) }


    /**
     * Calcula el pago mensual (PMT) de un "préstamo" SIN INTERÉS.
     * PMT = Principal / total_meses
     */
    fun calculateMonthlyPayment(principal: Double, years: Int): Double {
        if (principal <= 0.0) return 0.0
        val numberOfPayments = years * 12
        return principal / numberOfPayments
    }


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = Color(0xFFFBC02D)) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "COTIZACIÓN)", color= Black)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(text = "CALCULADORA", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 16.dp))


            OutlinedTextField(
                value = manzano,
                label = { Text(text = "Manzano") },
                onValueChange = { manzano = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = lote,
                label = { Text(text = "Lote") },
                onValueChange = { lote = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = descuento,
                label = { Text(text = "Descuento en Porcentaje (%)") },
                onValueChange = { descuento = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))


            OutlinedTextField(
                value = cuotaInicial,
                label = { Text(text = "Cuota Inicial") },
                onValueChange = { cuotaInicial = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))


            Button(
                onClick = {
                    val m = manzano.toDoubleOrNull() ?: 0.0
                    val l = lote.toDoubleOrNull() ?: 0.0
                    val d = descuento.toDoubleOrNull() ?: 0.0
                    val c = cuotaInicial.toDoubleOrNull() ?: 0.0


                    val cotizacionBase = m + l
                    val descuentoDecimal = d / 100.0

                    val valorNeto = cotizacionBase * (1.0 - descuentoDecimal)


                    val montoFinanciado = valorNeto - c


                    val mensualidadesMap = mutableMapOf<Int, Double>()
                    val periods = listOf(5, 7, 10, 15)

                    for (years in periods) {
                        mensualidadesMap[years] = calculateMonthlyPayment(
                            principal = montoFinanciado,
                            years = years
                        )
                    }


                    results = CalculationResults(
                        cotizacion = valorNeto,
                        cuotaInicial = c,
                        montoFinanciado = montoFinanciado,
                        descuentoAplicado = cotizacionBase * descuentoDecimal,
                        mensualidades = mensualidadesMap
                    )
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(text = "Cotizar")
            }
            Spacer(modifier = Modifier.height(24.dp))


            results?.let { res ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(Color(0xFFE8EAF6))
                        .padding(24.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    Column {

                        Text(
                            text = "Cotización:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                        Text(
                            text = res.formatCurrency(res.cotizacion),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFF3F51B5),
                            modifier = Modifier.padding(bottom = 16.dp)
                        )


                        Text(
                            text = "Cuota Inicial:",
                            style = MaterialTheme.typography.titleSmall,
                            color = Black
                        )
                        Text(
                            text = res.formatCurrency(res.cuotaInicial),
                            modifier = Modifier.padding(bottom = 16.dp)
                        )


                        Text(
                            text = "Monto a Financiar (0% Interés):",
                            style = MaterialTheme.typography.titleSmall,
                            color = Black
                        )
                        Text(
                            text = res.formatCurrency(res.montoFinanciado),
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        Text(
                            text = "Mensualidades en:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )


                        res.mensualidades.forEach { (years, payment) ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(Color(0xFFC5CAE9).copy(alpha = 0.3f))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "$years años: ${res.formatCurrency(payment)}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPlano(
    url: String,
    onBack: () -> Unit
){
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Plano o Ubicación") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = Color(0xFF673AB7)) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Mapa en Tiempo Real", color= Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Se abrirá el plano o ubicación en tu navegador web.",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 48.dp)
            )


            Text(
                text = "URL: $url",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Button(
                onClick = {
                    abrirEnNavegador(context, url)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
            ) {
                Text(text = "Ver Plano en Navegador")
            }
        }
    }
}


fun abrirEnNavegador(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        println("Error al abrir URL: ${e.message}")
    }
}