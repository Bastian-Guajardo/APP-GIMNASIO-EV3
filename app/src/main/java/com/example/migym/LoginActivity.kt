package com.example.migym

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var edtCorreo: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnIngresar: Button
    private lateinit var btnIrRegistro: Button
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // Si ya hay una sesion activa, va directo a la Lista
        if (auth.currentUser != null) {
            val intent = Intent(this, ListActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        // Enlazamos las vistas del layout con findViewById
        edtCorreo = findViewById(R.id.edtCorreo)
        edtPassword = findViewById(R.id.edtPassword)
        btnIngresar = findViewById(R.id.btnIngresar)
        btnIrRegistro = findViewById(R.id.btnIrRegistro)
    }

    // Funcion vinculada mediante android:onClick en el XML para el boton Ingresar
    fun onIngresarClick(view: View) {
        val correo = edtCorreo.text.toString().trim()
        val password = edtPassword.text.toString().trim()

        // 1. Validar correo vacio
        if (correo.isEmpty()) {
            edtCorreo.error = "Ingrese su correo electrónico"
            edtCorreo.requestFocus()
            return
        }

        // 2. Validar correo sin forma de correo
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = "Formato de correo electrónico inválido"
            edtCorreo.requestFocus()
            return
        }

        // 3. Validar clave de menos de 6 caracteres
        if (password.length < 6) {
            edtPassword.error = "La contraseña debe tener al menos 6 caracteres"
            edtPassword.requestFocus()
            return
        }

        // Si pasa las validaciones locales, consulta a Firebase
        auth.signInWithEmailAndPassword(correo, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "¡Bienvenido a Mi Gym!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, ListActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Funcion vinculada mediante android:onClick en el XML para ir a Registro
    fun onIrRegistroClick(view: View) {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}
