package com.example.micajero_virtual

import android.os.Bundle
import android.widget.Space
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.micajero_virtual.ui.theme.Micajero_virtualTheme
import com.example.micajero_virtual.ui.theme.Purple40
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MicajeroApp()
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicajeroApp(){
    val navController = rememberNavController()
    var showMenu by remember { mutableStateOf(false) }
    
    val cajero = remember { CajeroState() }
    Scaffold (
        topBar = {
            CenterAlignedTopAppBar(
                title = {Text("Mi cajero virtual")},
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Purple40,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = {showMenu = !showMenu}) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = {showMenu = false}
                    ) {
                        DropdownMenuItem(text = { Text("Inicio") }, onClick = {
                            navController.navigate("inicio")
                            showMenu = false
                    })
                    DropdownMenuItem(text = {Text("Operaciones") }, onClick = {
                        navController.navigate("operaciones")
                        showMenu = false
                    })
                    DropdownMenuItem(text = {Text("Historial") }, onClick = {
                        navController.navigate("historial")
                        showMenu = false
                    })
                    DropdownMenuItem(text = {Text("Acerca de")}, onClick = {
                        navController.navigate(route = "acerca")
                        showMenu = false
                    })
                    }
                }
            )
        }
    ){ padding ->
        NavHost(
            navController = navController,
            startDestination = "inicio",
            modifier = Modifier.padding(padding)

        ){
            composable("inicio") {     PantallaInicio(
                cajero = cajero,
                onNavigate = { ruta -> navController.navigate(ruta) }) }
            composable ("operaciones") { PantallaOperaciones(cajero) }
            composable ("historial"){ PantallaHistorial(cajero) }
            composable("acerca") { PantallaAcercade() }
        }

    }

}
@Composable
fun PantallaInicio(
    cajero: CajeroState,
    onNavigate: (String)-> Unit
){
    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Card (
            modifier = Modifier
                .width(500.dp)
                .height(200.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ){
            Column (
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Text(
                    text = "Saldo actual",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "S/ ${"%.2f".format(cajero.saldo)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row (
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ){
                    Button(onClick = { onNavigate("operaciones")}) {
                        Text(
                            text = "Retirar dinero"
                        )
                    }
                    Button(onClick = { onNavigate("operaciones")}) {
                        Text(
                            text = "Depositar dinero"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaOperaciones(cajero: CajeroState){
    var montoRetiro by remember { mutableStateOf("") }
    var montoDeposito by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ){
        Text(
            text = "Operaciones",
            style = MaterialTheme.typography.headlineSmall
        )

        Card (
            elevation = CardDefaults.cardElevation(6.dp)
        ){
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Retiros",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = montoRetiro,
                    onValueChange = { montoRetiro = it },
                    label = { Text("Monto a retirar") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val montoNum = montoRetiro.toDoubleOrNull()
                        if (montoNum == null || montoNum <= 0){
                            mensaje = "Monto inválido"
                        } else if (montoNum > cajero.saldo){
                            mensaje = "Saldo insuficiente"
                        } else {
                            cajero.saldo -= montoNum
                            cajero.historial.add("Retiro de S/ %.2f".format(montoNum))
                            mensaje = "Retiro exitoso"
                            montoRetiro = ""
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Retirar")
                }
            }
        }

        Card (
            elevation = CardDefaults.cardElevation(6.dp)
        ){
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Depósitos",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = montoDeposito,
                    onValueChange = { montoDeposito = it },
                    label = { Text("Monto a depositar") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val montoNum = montoDeposito.toDoubleOrNull()
                        if (montoNum == null || montoNum <= 0){
                            mensaje = "Monto inválido"
                        } else {
                            cajero.saldo += montoNum
                            cajero.historial.add("Depósito de S/ %.2f".format(montoNum))
                            mensaje = "Depósito exitoso"
                            montoDeposito = ""
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Depositar")
                }
            }
        }

        if (mensaje.isNotEmpty()){
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyLarge
            )
            Text("Saldo actual: S/ %.2f".format(cajero.saldo))
        }
    }
}


@Composable
fun PantallaHistorial(cajero: CajeroState){
    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ){
        Text(
            text = "Historial de transacciones",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (cajero.historial.isEmpty()) {
            Text(
                text = "No hay transacciones registradas",
                style = MaterialTheme.typography.bodyLarge
            )
        }else{
            LazyColumn (
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ){
                items(cajero.historial) { transaccion ->
                    Card(
                        elevation = CardDefaults.cardElevation(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ){
                        Text(
                            text = transaccion,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }

}

@Composable
fun PantallaAcercade(){
    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Card(
            elevation = CardDefaults.cardElevation(6.dp),
            modifier = Modifier.padding(16.dp)
        ){
            Column(
                modifier = Modifier
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Mi Cajero Virtual",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Versión: 1.0",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Autor: Curso TECSUP – Jetpack Compose",
                    style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MicajeroApp()
}