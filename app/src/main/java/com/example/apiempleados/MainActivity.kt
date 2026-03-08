package com.example.apiempleados

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.apiempleados.data.Persona
import com.example.apiempleados.ui.theme.ApiEmpleadosTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apiempleados.ui.viewmodel.PersonalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApiEmpleadosTheme {
                PersonalApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalApp(viewModel: PersonalViewModel = viewModel()) {
    val personas by viewModel.personas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }
    var personaEditando by remember { mutableStateOf<Persona?>(null) }

    val context = LocalContext.current
    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.mensajeMostrado()
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de personal") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Blue,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                personaEditando = null
                mostrarDialogo=true

            }) {
                Text("+")
            }

        }
    ) {
        paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)){
            if (isLoading){
                CircularProgressIndicator(modifier = Modifier.fillMaxSize())
            }
            LazyColumn() {
                items (personas){
                    persona -> PersonalCard(
                        persona = persona,
                        onEdit = {
                            mostrarDialogo= true
                            personaEditando = persona
                        },
                        onDelete = {
                            viewModel.eliminarPersona(persona.id)
                        }

                    )
                }

            }
        }
    }
    if (mostrarDialogo){
        PersonaDialog(
            persona = personaEditando,
            onDismiss = {mostrarDialogo=false},
            onSave = { nombre, apellido, email, telefono, puesto
                ->
                viewModel.guardarPersona(
                    Persona(
                        id = personaEditando?.id ?:0,
                        nombre = nombre,
                        apellido = apellido,
                        email = email,
                        telefono = telefono,
                         puesto= puesto
                    )
                )
                mostrarDialogo= false
            }
        )
    }
}

@Composable
fun PersonalCard(
    persona: Persona,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(15.dp)
        ) {
            Text(text = persona.nombre, style = MaterialTheme.typography.titleMedium)
            Text(text = persona.email)
            Text(text = persona.telefono)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                Button(onClick = onEdit) { Text("Editar") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onDelete) { Text("Eliminar") }

            }
        }
    }
}

@Composable
fun PersonaDialog(
    persona: Persona?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf(persona?.nombre ?: "") }
    var apellido by remember { mutableStateOf(persona?.apellido ?: "") }
    var email by remember { mutableStateOf(persona?.email ?: "") }
    var telefono by remember { mutableStateOf(persona?.telefono ?: "") }
    var puesto by remember { mutableStateOf(persona?.puesto ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (persona == null) "Nueva Persona" else "Editar Persona") },
        text = {
            Column {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                    },
                    label = { Text("Nombre") },
                )
                OutlinedTextField(
                    value = apellido,
                    onValueChange = {
                        apellido = it
                    },
                    label = { Text("Apellido") },
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                    },
                    label = { Text("Email") },
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = {
                        telefono = it
                    },
                    label = { Text("Telefono") },
                )
                OutlinedTextField(
                    value = puesto,
                    onValueChange = {
                        puesto = it
                    },
                    label = { Text("Puesto") },
                )

            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(nombre, apellido, email, telefono, puesto)
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancelar") }
        }

    )

}