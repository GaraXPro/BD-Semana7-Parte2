package com.example.bd_semana7

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Colores ───────────────────────────────────────────────────────────────────
private val Purple      = Color(0xFF6650A4)
private val PurpleLight = Color(0xFF7965AF)
private val BgColor     = Color(0xFFF5F0FF)
private val White       = Color(0xFFFFFFFF)
private val Divider     = Color(0xFFE0D8F5)
private val RedDelete   = Color(0xFFB00020)
private val GreenEdit   = Color(0xFF2E7D32)

// ── Activity ──────────────────────────────────────────────────────────────────
class MainActivity : ComponentActivity() {

    private lateinit var dbHelper: DatabaseOpenHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dbHelper = DatabaseOpenHelper(this)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgColor
                ) {
                    AddUserScreen(dbHelper)
                }
            }
        }
    }
}

// ── Pantalla principal ────────────────────────────────────────────────────────
@Composable
fun AddUserScreen(dbHelper: DatabaseOpenHelper) {

    val context = LocalContext.current

    var name     by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var age      by remember { mutableStateOf("") }
    var gender   by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }

    val genderOptions = listOf("Male", "Female", "Other")
    var expanded by remember { mutableStateOf(false) }

    // null = modo insertar | Int = modo editar (id del usuario)
    var editingUserId by remember { mutableStateOf<Int?>(null) }

    var users by remember { mutableStateOf(dbHelper.getAllUsers()) }

    var nameError     by remember { mutableStateOf(false) }
    var lastnameError by remember { mutableStateOf(false) }
    var ageError      by remember { mutableStateOf(false) }
    var genderError   by remember { mutableStateOf(false) }
    var phoneError    by remember { mutableStateOf(false) }
    var emailError    by remember { mutableStateOf(false) }

    // Función para limpiar el formulario
    fun clearForm() {
        name = ""; lastname = ""; age = ""
        gender = ""; phone = ""; email = ""
        editingUserId = null
        nameError = false; lastnameError = false; ageError = false
        genderError = false; phoneError = false; emailError = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 48.dp)
    ) {

        // ── Título ────────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(64.dp)
                    .background(Purple, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "👤", fontSize = 30.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "User Manager",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Purple
            )
            Text(
                text = if (editingUserId == null) "Registra y visualiza usuarios"
                       else "Editando usuario ID: $editingUserId",
                fontSize = 13.sp,
                color = if (editingUserId == null) Color.Gray else GreenEdit,
                fontWeight = if (editingUserId != null) FontWeight.SemiBold else FontWeight.Normal
            )
        }

        // ── Formulario ────────────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (editingUserId == null) White else Color(0xFFF0FFF0)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (editingUserId == null) "Nuevo Usuario" else "Actualizar Usuario",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = if (editingUserId == null) Purple else GreenEdit
                )

                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("Name") },
                    isError = nameError,
                    supportingText = { if (nameError) Text("Campo requerido") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple,
                        focusedLabelColor = Purple
                    )
                )

                // Lastname
                OutlinedTextField(
                    value = lastname,
                    onValueChange = { lastname = it; lastnameError = false },
                    label = { Text("Lastname") },
                    isError = lastnameError,
                    supportingText = { if (lastnameError) Text("Campo requerido") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple,
                        focusedLabelColor = Purple
                    )
                )

                // Age
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it; ageError = false },
                    label = { Text("Age") },
                    isError = ageError,
                    supportingText = { if (ageError) Text("Ingresa una edad valida") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple,
                        focusedLabelColor = Purple
                    )
                )

                // Gender dropdown
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (genderError) 2.dp else 1.dp,
                                color = if (genderError) Color.Red
                                        else if (expanded) Purple
                                        else Color(0xFF79747E),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { expanded = true }
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (gender.isEmpty()) "Gender" else gender,
                                color = if (gender.isEmpty()) Color.Gray else Color.Black,
                                fontSize = 16.sp
                            )
                            Text(text = "▼", color = Color.Gray, fontSize = 12.sp)
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            genderOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        gender = option
                                        genderError = false
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    if (genderError) {
                        Text(
                            text = "Selecciona un genero",
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                }

                // Phone
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; phoneError = false },
                    label = { Text("Phone") },
                    isError = phoneError,
                    supportingText = { if (phoneError) Text("Campo requerido") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple,
                        focusedLabelColor = Purple
                    )
                )

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; emailError = false },
                    label = { Text("Email") },
                    isError = emailError,
                    supportingText = { if (emailError) Text("Ingresa un email valido") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple,
                        focusedLabelColor = Purple
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Botón Insert / Update
                Button(
                    onClick = {
                        // Validar campos
                        nameError     = name.isBlank()
                        lastnameError = lastname.isBlank()
                        ageError      = age.toIntOrNull() == null
                        genderError   = gender.isBlank()
                        phoneError    = phone.isBlank()
                        emailError    = email.isBlank() || !email.contains("@")

                        if (!nameError && !lastnameError && !ageError &&
                            !genderError && !phoneError && !emailError
                        ) {
                            if (editingUserId == null) {
                                // ── INSERTAR ──────────────────────────────
                                val success = dbHelper.insertUser(
                                    name, lastname,
                                    age.toIntOrNull() ?: 0,
                                    gender, phone, email
                                )
                                if (success) {
                                    Toast.makeText(context, "Usuario insertado correctamente", Toast.LENGTH_SHORT).show()
                                    users = dbHelper.getAllUsers()
                                    clearForm()
                                } else {
                                    Toast.makeText(context, "Error al insertar el usuario", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                // ── ACTUALIZAR ────────────────────────────
                                val success = dbHelper.updateUser(
                                    editingUserId!!,
                                    name, lastname,
                                    age.toIntOrNull() ?: 0,
                                    gender, phone, email
                                )
                                if (success) {
                                    Toast.makeText(context, "Usuario actualizado correctamente", Toast.LENGTH_SHORT).show()
                                    users = dbHelper.getAllUsers()
                                    clearForm()
                                } else {
                                    Toast.makeText(context, "Error al actualizar el usuario", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (editingUserId == null) Purple else GreenEdit
                    )
                ) {
                    Text(
                        text = if (editingUserId == null) "Insert User" else "Update User",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Botón Cancelar edición (solo visible en modo editar)
                if (editingUserId != null) {
                    OutlinedButton(
                        onClick = { clearForm() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Purple)
                    ) {
                        Text("Cancelar edicion", fontSize = 14.sp)
                    }
                }
            }
        }

        // ── Lista de usuarios ─────────────────────────────────────────────────
        if (users.isNotEmpty()) {
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Usuarios registrados: ${users.size}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Purple,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            users.forEach { user ->
                UserRow(
                    user = user,
                    onDelete = {
                        val id = user["id"] as Int
                        if (dbHelper.deleteUser(id)) {
                            users = dbHelper.getAllUsers()
                            Toast.makeText(context, "Usuario eliminado correctamente", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Error al eliminar el usuario", Toast.LENGTH_LONG).show()
                        }
                    },
                    onEdit = {
                        // Cargar datos del usuario en el formulario
                        editingUserId = user["id"] as Int
                        name          = user["name"] as String
                        lastname      = user["lastname"] as String
                        age           = (user["age"] as Int).toString()
                        gender        = user["gender"] as String
                        phone         = user["phone"] as String
                        email         = user["email"] as String
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

// ── Tarjeta de usuario con botones Edit y Delete ──────────────────────────────
@Composable
fun UserRow(
    user: Map<String, Any>,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Avatar + nombre
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(40.dp)
                        .background(BgColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (user["name"] as? String)
                            ?.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        fontWeight = FontWeight.Bold,
                        color = Purple,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${user["name"]} ${user["lastname"]}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "ID: ${user["id"]}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            HorizontalDivider(color = Divider)

            UserInfoRow("Edad",     "${user["age"]} a\u00f1os")
            UserInfoRow("G\u00e9nero",   "${user["gender"]}")
            UserInfoRow("Tel\u00e9fono", "${user["phone"]}")
            UserInfoRow("Email",    "${user["email"]}")

            Spacer(modifier = Modifier.height(8.dp))

            // Botones Edit y Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenEdit)
                ) {
                    Text("Edit", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RedDelete)
                ) {
                    Text("Delete", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun UserInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label: ",
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = PurpleLight,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            color = Color.DarkGray
        )
    }
}
