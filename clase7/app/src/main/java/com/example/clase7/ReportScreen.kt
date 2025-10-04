package com.example.clase7

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(navController: NavController) {
    val context = LocalContext.current
    val activity = context as Activity

    val titleText = stringResource(R.string.report_screen_title)
    val labelCurso = stringResource(R.string.field_curso)
    val labelAnio = stringResource(R.string.field_anio)
    val labelSemestre = stringResource(R.string.field_semestre)
    val labelFecha = stringResource(R.string.field_fecha)
    val labelComentarios = stringResource(R.string.field_comentarios)
    val placeholderFecha = stringResource(R.string.placeholder_fecha)
    val buttonAdjuntarText = stringResource(R.string.button_adjuntar_archivo)
    val buttonEnviarText = stringResource(R.string.button_enviar_informe)
    val toastExito = stringResource(R.string.toast_informe_enviado)
    val backDesc = stringResource(R.string.content_description_icon_back)
    val archivoSeleccionadoText = stringResource(R.string.archivo_seleccionado)

    var curso by remember { mutableStateOf("") }
    var año by remember { mutableStateOf("") }
    var semestre by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var comentarios by remember { mutableStateOf("") }
    var archivoUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        archivoUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titleText) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = backDesc
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            OutlinedTextField(
                value = curso,
                onValueChange = { curso = it },
                label = { Text(labelCurso) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = año,
                onValueChange = { año = it },
                label = { Text(labelAnio) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = semestre,
                onValueChange = { semestre = it },
                label = { Text(labelSemestre) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = fecha,
                onValueChange = { fecha = it },
                label = { Text(labelFecha) },
                placeholder = { Text(placeholderFecha) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = comentarios,
                onValueChange = { comentarios = it },
                label = { Text(labelComentarios) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 5
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { launcher.launch("*/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.FileUpload,
                    contentDescription = stringResource(R.string.content_description_attach_file),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(buttonAdjuntarText)
            }

            archivoUri?.let {
                Text(
                    text = archivoSeleccionadoText.replace("%1\$s", it.lastPathSegment ?: ""),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val db = Firebase.firestore
                    val report = hashMapOf(
                        "curso" to curso,
                        "año" to año,
                        "semestre" to semestre,
                        "fecha" to fecha,
                        "comentarios" to comentarios,
                        "archivoUri" to archivoUri?.toString() // opcional
                    )

                    db.collection("informes")
                        .add(report)
                        .addOnSuccessListener {
                            Toast.makeText(context, toastExito, Toast.LENGTH_SHORT).show()
                            curso = ""
                            año = ""
                            semestre = ""
                            fecha = ""
                            comentarios = ""
                            archivoUri = null
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(buttonEnviarText)
            }
        }
    }
}
