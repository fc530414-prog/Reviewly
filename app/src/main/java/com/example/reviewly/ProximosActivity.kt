package com.example.reviewly

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.reviewly.model.albumfav
import com.example.reviewly.utils.LightSensorManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class ProximosActivity : AppCompatActivity() {

    private lateinit var botonnav: BottomNavigationView
    private lateinit var gridProximos: GridLayout
    private lateinit var tvEstadoProximos: TextView
    private lateinit var dbhelper: Databasehelper
    private lateinit var lightSensorManager: LightSensorManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_proximos)

        botonnav = findViewById(R.id.bottomNavigation)
        gridProximos = findViewById(R.id.gridProximos)
        tvEstadoProximos = findViewById(R.id.tvEstadoProximos)
        dbhelper = Databasehelper(this)

        lightSensorManager = LightSensorManager(this).apply {
            onThemeChanged = { isDark ->
                val bgView = findViewById<ImageView>(R.id.backgroundView)
                LightSensorManager.aplicarTemaVista(findViewById(R.id.main), bgView, botonnav, isDark)
            }
        }

        menuNavegacion()
        consultarProximos()
    }

    override fun onResume() {
        super.onResume()
        botonnav.selectedItemId = R.id.nav_proximos
        lightSensorManager.startListening()
        consultarProximos()
    }

    override fun onPause() {
        super.onPause()
        lightSensorManager.stopListening()
    }

    private fun menuNavegacion() {
        botonnav.selectedItemId = R.id.nav_proximos

        botonnav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_favoritos -> {
                    startActivity(Intent(this, Favact::class.java))
                    finish()
                    true
                }
                R.id.nav_proximos -> true
                R.id.nav_perfil -> {
                    startActivity(Intent(this, PerfilActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_salir -> {
                    cerrarSesion()
                    true
                }
                else -> false
            }
        }
    }

    private fun mostrarProximos(proximos: List<albumfav>) {
        gridProximos.removeAllViews()

        if (proximos.isEmpty()) {
            tvEstadoProximos.text = "No tienes ningún contenido en Próximos a ver"
            tvEstadoProximos.visibility = View.VISIBLE
        } else {
            tvEstadoProximos.visibility = View.GONE
        }

        for (album in proximos) {
            val vistaalbum = layoutInflater.inflate(
                R.layout.item_favorito,
                gridProximos,
                false
            )

            val imgalbun = vistaalbum.findViewById<ImageView>(R.id.imgfavorito)

            Glide.with(this)
                .load(album.imagen)
                .centerCrop()
                .into(imgalbun)

            vistaalbum.setOnClickListener {
                val intent = Intent(this, detaActivity::class.java).apply {
                    putExtra("ID_ALBUM", album.albumid)
                    putExtra("NOMBRE_ALBUM", album.nombreAlbum)
                    putExtra("ARTISTA_ALBUM", album.artista)
                    putExtra("GENERO_ALBUM", album.genero)
                    putExtra("CANCIONES_ALBUM", album.canciones)
                    putExtra("FECHA_ALBUM", album.fecha)
                    putExtra("IMAGEN_ALBUM", album.imagen)
                    putExtra("DESCRIPCION_ALBUM", album.descripcion)
                    putExtra("TIPO_MEDIA", album.tipoMedia)
                }
                startActivity(intent)
            }

            gridProximos.addView(vistaalbum)
        }
    }

    private fun consultarProximos() {
        val proximos = dbhelper.obtenerProximos()

        gridProximos.removeAllViews()

        if (proximos.isEmpty()) {
            tvEstadoProximos.visibility = View.VISIBLE
            tvEstadoProximos.text = "No tienes ningún contenido en Próximos a ver"
        } else {
            tvEstadoProximos.visibility = View.GONE
            mostrarProximos(proximos)
        }
    }

    private fun cerrarSesion() {
        FirebaseAuth.getInstance().signOut()
        val sharedPreferences = getSharedPreferences("SesionPrefs", MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("is_logged_in", false).apply()

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
