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

class Favact : AppCompatActivity() {

    private lateinit var botonnav: BottomNavigationView
    private lateinit var gridfavoritos: GridLayout
    private lateinit var tvestadofavorito: TextView
    private lateinit var dbhelper: Databasehelper
    private lateinit var lightSensorManager: LightSensorManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favact)

        botonnav = findViewById(R.id.bottomNavigation)
        gridfavoritos = findViewById(R.id.gridfavoritos)
        tvestadofavorito = findViewById(R.id.tvEstadoFavoritos)
        dbhelper = Databasehelper(this)

        lightSensorManager = LightSensorManager(this).apply {
            onThemeChanged = { isDark ->
                val bgView = findViewById<ImageView>(R.id.backgroundView)
                LightSensorManager.aplicarTemaVista(findViewById(R.id.main), bgView, botonnav, isDark)
            }
        }

        menuNavegacion()
        consultarfavorito()
    }

    override fun onResume() {
        super.onResume()
        botonnav.selectedItemId = R.id.nav_favoritos
        lightSensorManager.startListening()
        consultarfavorito()
    }

    override fun onPause() {
        super.onPause()
        lightSensorManager.stopListening()
    }

    private fun menuNavegacion() {
        botonnav.selectedItemId = R.id.nav_favoritos

        botonnav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_favoritos -> true
                R.id.nav_proximos -> {
                    startActivity(Intent(this, ProximosActivity::class.java))
                    finish()
                    true
                }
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

    private fun mostraralbunesfavoritos(favoritos: List<albumfav>) {
        gridfavoritos.removeAllViews()

        if (favoritos.isEmpty()) {
            tvestadofavorito.text = "No tienes ningún elemento en favoritos"
            tvestadofavorito.visibility = View.VISIBLE
        } else {
            tvestadofavorito.visibility = View.GONE
        }

        for (album in favoritos) {
            val vistaalbum = layoutInflater.inflate(
                R.layout.item_favorito,
                gridfavoritos,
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

            gridfavoritos.addView(vistaalbum)
        }
    }

    private fun consultarfavorito() {
        val favoritos = dbhelper.obteneralbumesfav()

        gridfavoritos.removeAllViews()

        if (favoritos.isEmpty()) {
            tvestadofavorito.visibility = View.VISIBLE
            tvestadofavorito.text = "No tienes ningún elemento en favoritos"
        } else {
            tvestadofavorito.visibility = View.GONE
            mostraralbunesfavoritos(favoritos)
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
