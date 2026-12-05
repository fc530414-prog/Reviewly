package com.example.reviewly

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etCorreo: EditText
    private lateinit var etPass: EditText
    private lateinit var BtnIngresar: Button
    private lateinit var dbHelper: Databasehelper

    private lateinit var auth: FirebaseAuth
    private lateinit var credentialManager: CredentialManager
    private lateinit var btngoogle: ImageButton
    private lateinit var btngithub: ImageButton
    private lateinit var tvCrearCuenta: TextView

    override fun onStart() {
        super.onStart()
        val sharedPreferences = getSharedPreferences("SesionPrefs", MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)

        if (isLoggedIn || auth.currentUser != null) {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        etCorreo = findViewById(R.id.etCorreo)
        etPass = findViewById(R.id.etPass)
        BtnIngresar = findViewById(R.id.BtnIngresar)
        dbHelper = Databasehelper(this)

        btngoogle = findViewById(R.id.btngoogle)
        btngithub = findViewById(R.id.btngithub)
        auth = FirebaseAuth.getInstance()
        credentialManager = CredentialManager.create(this)

        tvCrearCuenta = findViewById(R.id.tvcrearcuenta)

        tvCrearCuenta.setOnClickListener {
            val intent = Intent(this, Activity_Registro::class.java)
            startActivity(intent)
        }

        BtnIngresar.setOnClickListener {
            iniciarSesion()
        }

        btngoogle.setOnClickListener {
            iniciarSesionGoogle()
        }

        btngithub.setOnClickListener {
            iniciarSesionGithub()
        }
    }

    private fun iniciarSesion() {
        val correo = etCorreo.text.toString().trim()
        val password = etPass.text.toString().trim()

        if (correo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val resultado = dbHelper.validarUsuario(correo, password)

        if (resultado) {
            val sharedPreferences = getSharedPreferences("SesionPrefs", MODE_PRIVATE)
            sharedPreferences.edit().putBoolean("is_logged_in", true).apply()

            Toast.makeText(this, "Inicio de sesión correcto", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
        }
    }

    private fun auntefire(idToken: String) {
        val credencialFirebase = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credencialFirebase).addOnCompleteListener(this) { inicio ->
            if (inicio.isSuccessful) {
                val usuario = auth.currentUser
                completarInicioSesionSocial(usuario?.displayName ?: "Usuario Google")
            } else {
                Toast.makeText(this, "Error al iniciar con Firebase", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun procesarcredencial(credential: Credential) {
        if (credential is CustomCredential && credential.type ==
            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            try {
                val credentialGoogle = GoogleIdTokenCredential.createFrom(credential.data)
                auntefire(credentialGoogle.idToken)
            } catch (e: GoogleIdTokenParsingException) {
                Toast.makeText(this, "Credencial inválida", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun iniciarSesionGoogle() {
        val inicioGoogle = GetSignInWithGoogleOption.Builder(
            getString(R.string.default_web_client_id)
        ).build()

        val solicitud = GetCredentialRequest.Builder()
            .addCredentialOption(inicioGoogle)
            .build()

        lifecycleScope.launch {
            try {
                val resultado = credentialManager.getCredential(
                    context = this@MainActivity,
                    request = solicitud
                )
                procesarcredencial(resultado.credential)
            } catch (e: GetCredentialException) {
                Toast.makeText(this@MainActivity, "Error al iniciar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun iniciarSesionGithub() {
        val provider = OAuthProvider.newBuilder("github.com")
        provider.scopes = listOf("user:email")

        val pendingResultTask = auth.pendingAuthResult
        if (pendingResultTask != null) {
            pendingResultTask.addOnSuccessListener { authResult ->
                val user = authResult.user
                completarInicioSesionSocial(user?.displayName ?: user?.email ?: "Usuario GitHub")
            }.addOnFailureListener { e ->
                Toast.makeText(this, "Error con GitHub: ${e.message}", Toast.LENGTH_LONG).show()
            }
        } else {
            auth.startActivityForSignInWithProvider(this, provider.build())
                .addOnSuccessListener { authResult ->
                    val user = authResult.user
                    completarInicioSesionSocial(user?.displayName ?: user?.email ?: "Usuario GitHub")
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error con GitHub: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun completarInicioSesionSocial(nombreUsuario: String) {
        val sharedPreferences = getSharedPreferences("SesionPrefs", MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("is_logged_in", true).apply()

        Toast.makeText(this, "Bienvenido $nombreUsuario", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}
