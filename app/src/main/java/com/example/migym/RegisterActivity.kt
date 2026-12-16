package com.example.migym

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegisterActivity : AppCompatActivity() {

    private lateinit var edtNombre: EditText
    private lateinit var edtCorreoRegistro: EditText
    private lateinit var edtPasswordRegistro: EditText
    private lateinit var edtPasswordConfirm: EditText
    private lateinit var rgNivelEntrenamiento: RadioGroup
    private lateinit var cbTerminos: CheckBox
    private lateinit var btnRegistrar: Button
    private lateinit var btnVolverLogin: Button
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        // Enlazamos las vistas del layout con findViewById
        edtNombre = findViewById(R.id.edtNombre)
        edtCorreoRegistro = findViewById(R.id.edtCorreoRegistro)
        edtPasswordRegistro = findViewById(R.id.edtPasswordRegistro)
        edtPasswordConfirm = findViewById(R.id.edtPasswordConfirm)
        rgNivelEntrenamiento = findViewById(R.id.rgNivelEntrenamiento)
        cbTerminos = findViewById(R.id.cbTerminos)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        btnVolverLogin = findViewById(R.id.btnVolverLogin)
    }

    // Funcion vinculada mediante android:onClick en el XML para el boton Registrar
    fun onRegistrarClick(view: View) {
        val nombre = edtNombre.text.toString().trim()
        val correo = edtCorreoRegistro.text.toString().trim()
        val password = edtPasswordRegistro.text.toString().trim()
        val passwordConfirm = edtPasswordConfirm.text.toString().trim()

        // 1. Validar nombre vacio
        if (nombre.isEmpty()) {
            edtNombre.error = "Ingrese su nombre completo"
            edtNombre.requestFocus()
            return
        }

        // 2. Validar correo vacio
        if (correo.isEmpty()) {
            edtCorreoRegistro.error = "Ingrese su correo electrónico"
            edtCorreoRegistro.requestFocus()
            return
        }

        // 3. Validar formato de correo
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreoRegistro.error = "Formato de correo electrónico inválido"
            edtCorreoRegistro.requestFocus()
            return
        }

        // 4. Validar clave corta (< 6 caracteres)
        if (password.length < 6) {
            edtPasswordRegistro.error = "La contraseña debe tener al menos 6 caracteres"
            edtPasswordRegistro.requestFocus()
            return
        }

        // 5. Validar claves distintas
        if (password != passwordConfirm) {
            edtPasswordConfirm.error = "Las contraseñas no coinciden"
            edtPasswordConfirm.requestFocus()
            return
        }

        // 6. Validar terminos sin marcar
        if (!cbTerminos.isChecked) {
            Toast.makeText(this, "Debe aceptar los términos y condiciones", Toast.LENGTH_SHORT).show()
            return
        }

        // Leer la opcion del RadioGroup
        val selectedId = rgNivelEntrenamiento.checkedRadioButtonId
        val rbSeleccionado = findViewById<RadioButton>(selectedId)
        val nivel = rbSeleccionado?.text?.toString() ?: "Principiante"

        // Crear la cuenta en Firebase
        auth.createUserWithEmailAndPassword(correo, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Registro exitoso para $nombre ($nivel)",
                        Toast.LENGTH_LONG
                    ).show()

                    // Importante: cerramos la sesion creada por Firebase para que no quede abierta
                    auth.signOut()

                    // Volvemos al Login
                    finish()
                } else {
                    if (task.exception is FirebaseAuthUserCollisionException) {
                        edtCorreoRegistro.error = "Este correo ya tiene una cuenta registrada"
                        edtCorreoRegistro.requestFocus()
                    } else {
                        Toast.makeText(
                            this,
                            "Error al registrar: ${task.exception?.localizedMessage}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
    }

    // Funcion vinculada mediante android:onClick en el XML para volver al Login
    fun onVolverLoginClick(view: View) {
        finish()
    }
}
