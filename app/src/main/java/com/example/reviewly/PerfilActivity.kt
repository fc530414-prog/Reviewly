package com.example.reviewly

import android.content.Intent
import android.net.Uri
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

class PerfilActivity : AppCompatActivity() {

    private lateinit var gridfavoritosPerfil: GridLayout
    private lateinit var tvEstadoFavoritosPerfil: TextView
    private lateinit var gridproximosPerfil: GridLayout
    private lateinit var tvEstadoProximosPerfil: TextView

    private lateinit var botonnav: BottomNavigationView
    private lateinit var dbhelper: Databasehelper

    private lateinit var tvLabelNombre: TextView
    private lateinit var imgPerfilDefault: ImageView
    private lateinit var auth: FirebaseAuth
    private lateinit var lightSensorManager: LightSensorManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)

        gridfavoritosPerfil = findViewById(R.id.gridfavoritosPerfil)
        tvEstadoFavoritosPerfil = findViewById(R.id.tvEstadoFavoritosPerfil)
        gridproximosPerfil = findViewById(R.id.gridproximosPerfil)
        tvEstadoProximosPerfil = findViewById(R.id.tvEstadoProximosPerfil)

        botonnav = findViewById(R.id.bottomNavigation)
        dbhelper = Databasehelper(this)
        auth = FirebaseAuth.getInstance()
        imgPerfilDefault = findViewById(R.id.imgPerfilDefault)
        tvLabelNombre = findViewById(R.id.tvLabelNombre)

        val usuario = auth.currentUser
        val imagen: Uri? = usuario?.photoUrl

        Glide.with(this)
            .load(imagen)
            .placeholder(R.mipmap.ic_launcher_round)
            .centerCrop()
            .into(imgPerfilDefault)

        val savedName = getSharedPreferences("SesionPrefs", MODE_PRIVATE).getString("username", null)
        tvLabelNombre.text = savedName ?: usuario?.displayName ?: "Usuario"

        lightSensorManager = LightSensorManager(this).apply {
            onThemeChanged = { isDark ->
                val bgView = findViewById<ImageView>(R.id.backgroundView)
                LightSensorManager.aplicarTemaVista(findViewById(R.id.main), bgView, botonnav, isDark)
            }
        }

        menuNavegacion()
        consultarFavoritos()
        consultarProximos()
    }

    override fun onResume() {
        super.onResume()
        botonnav.selectedItemId = R.id.nav_perfil
        lightSensorManager.startListening()
        consultarFavoritos()
        consultarProximos()
    }

    override fun onPause() {
        super.onPause()
        lightSensorManager.stopListening()
    }

    private fun consultarFavoritos() {
        val favoritos = dbhelper.obteneralbumesfav()
        gridfavoritosPerfil.removeAllViews()

        if (favoritos.isEmpty()) {
            tvEstadoFavoritosPerfil.visibility = View.VISIBLE
            tvEstadoFavoritosPerfil.text = "No tienes ningún elemento en favoritos"
        } else {
            tvEstadoFavoritosPerfil.visibility = View.GONE
            mostrarAlbunesFavoritos(favoritos)
        }
    }

    private fun mostrarAlbunesFavoritos(favoritos: List<albumfav>) {
        gridfavoritosPerfil.removeAllViews()

        for (album in favoritos) {
            val vistaalbum = layoutInflater.inflate(
                R.layout.item_favorito,
                gridfavoritosPerfil,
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

            gridfavoritosPerfil.addView(vistaalbum)
        }
    }

    private fun consultarProximos() {
        val proximos = dbhelper.obtenerProximos()
        gridproximosPerfil.removeAllViews()

        if (proximos.isEmpty()) {
            tvEstadoProximosPerfil.visibility = View.VISIBLE
            tvEstadoProximosPerfil.text = "No tienes ningún contenido en Próximos a ver"
        } else {
            tvEstadoProximosPerfil.visibility = View.GONE
            mostrarProximosPerfil(proximos)
        }
    }

    private fun mostrarProximosPerfil(proximos: List<albumfav>) {
        gridproximosPerfil.removeAllViews()

        for (album in proximos) {
            val vistaalbum = layoutInflater.inflate(
                R.layout.item_favorito,
                gridproximosPerfil,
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

            gridproximosPerfil.addView(vistaalbum)
        }
    }

    private fun menuNavegacion() {
        botonnav.selectedItemId = R.id.nav_perfil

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
                R.id.nav_proximos -> {
                    startActivity(Intent(this, ProximosActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_perfil -> true
                R.id.nav_salir -> {
                    cerrarSesion()
                    true
                }
                else -> false
            }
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
