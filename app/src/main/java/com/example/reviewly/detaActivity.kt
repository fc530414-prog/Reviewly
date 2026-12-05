package com.example.reviewly

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.reviewly.utils.LightSensorManager
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

class detaActivity : AppCompatActivity() {

    companion object {
        private const val CANAL_ID = "canal_general"
        private const val NOTIFICACION_ID = 1
        private const val NOTIFICACION_ELIMINADO_ID = 2
        private const val NOTIFICACION_RESENA_ID = 3
        private const val CODIGO_PERMISO = 100
    }

    private lateinit var imgPortadaDetalle: ImageView
    private lateinit var tvNombreAlbumDetalle: TextView
    private lateinit var tvArtistaAlbumDetalle: TextView
    private lateinit var tvAlbumDetalle: TextView
    private lateinit var tvTipoMediaDetalle: TextView
    private lateinit var btnFavorito: ImageButton
    private lateinit var btnProximo: ImageButton

    private lateinit var ratingBarResena: RatingBar
    private lateinit var etComentarioResena: EditText
    private lateinit var btnGuardarResena: Button

    private lateinit var db: Databasehelper
    private lateinit var lightSensorManager: LightSensorManager

    private var albmufavorito = false
    private var esProximo = false
    private var pendingNombreAlbum: String? = null
    private var idAlbum: Long = -1L
    private var nombreAlbum: String = "Sin nombre"
    private var artistaAlbum: String = "Desconocido"
    private var generoAlbum: String = "N/A"
    private var cancionesAlbum: Int = 1
    private var fecha: String = "2026"
    private var imagenAlbum: String = ""
    private var descripcionAlbum: String = ""
    private var tipoMedia: String = "Contenido"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_deta)

        imgPortadaDetalle = findViewById(R.id.imgPortadaDetalle)
        tvNombreAlbumDetalle = findViewById(R.id.tvNombreAlbumDetalle)
        tvArtistaAlbumDetalle = findViewById(R.id.tvArtistaAlbumDetalle)
        tvAlbumDetalle = findViewById(R.id.tvAlbumDetalle)
        tvTipoMediaDetalle = findViewById(R.id.tvTipoMediaDetalle)
        btnFavorito = findViewById(R.id.btnFavorito)
        btnProximo = findViewById(R.id.btnProximo)

        ratingBarResena = findViewById(R.id.ratingBarResena)
        etComentarioResena = findViewById(R.id.etComentarioResena)
        btnGuardarResena = findViewById(R.id.btnGuardarResena)

        db = Databasehelper(this)

        configurarEfectoCristal()

        lightSensorManager = LightSensorManager(this).apply {
            onThemeChanged = { isDark ->
                val bgView = findViewById<ImageView>(R.id.backgroundView)
                LightSensorManager.aplicarTemaVista(findViewById(R.id.main), bgView, null, isDark)
            }
        }

        mostrarInformacionAlbm()
        configurarResena()
        crearCanalNoti()
    }

    override fun onResume() {
        super.onResume()
        lightSensorManager.startListening()
    }

    override fun onPause() {
        super.onPause()
        lightSensorManager.stopListening()
    }

    private fun mostrarInformacionAlbm() {
        idAlbum = intent.getLongExtra("ID_ALBUM", 1)
        nombreAlbum = intent.getStringExtra("NOMBRE_ALBUM") ?: "Sin nombre"
        artistaAlbum = intent.getStringExtra("ARTISTA_ALBUM") ?: "Desconocido"
        generoAlbum = intent.getStringExtra("GENERO_ALBUM") ?: "General"
        cancionesAlbum = intent.getIntExtra("CANCIONES_ALBUM", 1)
        fecha = intent.getStringExtra("FECHA_ALBUM") ?: "2026"
        imagenAlbum = intent.getStringExtra("IMAGEN_ALBUM") ?: ""
        descripcionAlbum = intent.getStringExtra("DESCRIPCION_ALBUM") ?: ""
        tipoMedia = intent.getStringExtra("TIPO_MEDIA") ?: "Contenido"

        tvNombreAlbumDetalle.text = nombreAlbum
        tvArtistaAlbumDetalle.text = artistaAlbum
        tvTipoMediaDetalle.text = "$tipoMedia • $generoAlbum"

        if (descripcionAlbum.isNotEmpty()) {
            tvAlbumDetalle.text = descripcionAlbum
        } else {
            tvAlbumDetalle.text = "Sin descripción detallada disponible para $nombreAlbum."
        }

        Glide.with(this@detaActivity)
            .load(imagenAlbum)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .into(imgPortadaDetalle)

        if (idAlbum != -1L) {
            albmufavorito = db.existealbumfavorito(idAlbum)
            if (albmufavorito) {
                btnFavorito.setImageResource(R.drawable.ic_favorite_filled)
            } else {
                btnFavorito.setImageResource(R.drawable.ic_favorite_border)
            }

            esProximo = db.existeProximo(idAlbum)
            if (esProximo) {
                btnProximo.setImageResource(R.drawable.ic_bookmark_filled)
            } else {
                btnProximo.setImageResource(R.drawable.ic_bookmark_border)
            }
        }

        btnFavorito.setOnClickListener {
            if (albmufavorito) {
                val eliminar = db.eliminaralbumfavorito(idAlbum)
                if (eliminar) {
                    albmufavorito = false
                    btnFavorito.setImageResource(R.drawable.ic_favorite_border)
                    Toast.makeText(this, "Elemento $nombreAlbum eliminado de favoritos", Toast.LENGTH_SHORT).show()
                    mostrarnotiEliminado()
                }
            } else {
                val guardado = db.guardarAlbumFavoritos(
                    albumId = idAlbum,
                    nombreAlbum = nombreAlbum,
                    artista = artistaAlbum,
                    genero = generoAlbum,
                    canciones = cancionesAlbum,
                    fecha = fecha,
                    imagen = imagenAlbum,
                    descripcion = descripcionAlbum,
                    tipoMedia = tipoMedia
                )

                if (guardado) {
                    albmufavorito = true
                    btnFavorito.setImageResource(R.drawable.ic_favorite_filled)
                    Toast.makeText(this, "Elemento $nombreAlbum agregado a favoritos", Toast.LENGTH_SHORT).show()
                    mostrarnoti(nombreAlbum)
                } else {
                    Toast.makeText(this, "Error al guardar $nombreAlbum en favoritos", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnProximo.setOnClickListener {
            if (esProximo) {
                val eliminar = db.eliminarProximo(idAlbum)
                if (eliminar) {
                    esProximo = false
                    btnProximo.setImageResource(R.drawable.ic_bookmark_border)
                    Toast.makeText(this, "Eliminado de Próximos a ver", Toast.LENGTH_SHORT).show()
                }
            } else {
                val guardado = db.guardarProximo(
                    albumId = idAlbum,
                    nombreAlbum = nombreAlbum,
                    artista = artistaAlbum,
                    genero = generoAlbum,
                    canciones = cancionesAlbum,
                    fecha = fecha,
                    imagen = imagenAlbum,
                    descripcion = descripcionAlbum,
                    tipoMedia = tipoMedia
                )
                if (guardado) {
                    esProximo = true
                    btnProximo.setImageResource(R.drawable.ic_bookmark_filled)
                    Toast.makeText(this, "Agregado a Próximos a ver", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun configurarResena() {
        if (idAlbum == -1L) return

        val resenaGuardada = db.obtenerResena(idAlbum)
        if (resenaGuardada != null) {
            ratingBarResena.rating = resenaGuardada.rating
            etComentarioResena.setText(resenaGuardada.comentario)
            btnGuardarResena.text = "Guardar reseña"
        }

        btnGuardarResena.setOnClickListener {
            val rating = ratingBarResena.rating
            val comentario = etComentarioResena.text.toString().trim()

            if (rating == 0f || comentario.isEmpty()) {
                Toast.makeText(this, "Por favor puntea con estrellas y escribe tu crítica", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val esNueva = db.guardarOActualizarResena(idAlbum, rating, comentario)
            if (esNueva) {
                mostrarnotiResena("Se guardó tu reseña", "Guardaste tu crítica para $nombreAlbum ⭐ ${rating.toInt()}/5")
                Toast.makeText(this, "Se guardó tu reseña", Toast.LENGTH_SHORT).show()
            } else {
                mostrarnotiResena("Se editó la reseña", "Actualizaste tu crítica para $nombreAlbum ⭐ ${rating.toInt()}/5")
                Toast.makeText(this, "Se editó la reseña", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurarEfectoCristal() {
        val radius = 16f
        val rootView = window.decorView.findViewById<ViewGroup>(android.R.id.content)
        val windowBackground = window.decorView.background

        val blurIds = intArrayOf(R.id.blurViewDetalle, R.id.blurViewResena)
        for (id in blurIds) {
            val blurView = findViewById<BlurView>(id) ?: continue
            blurView.setupWith(rootView, RenderScriptBlur(this))
                .setFrameClearDrawable(windowBackground)
                .setBlurRadius(radius)
            blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
            blurView.clipToOutline = true
        }
    }

    private fun crearCanalNoti() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                "Notificaciones generales",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Canal de envío de notificaciones de Reviewly"
            }
            val adminNotificaciones = getSystemService(NotificationManager::class.java)
            adminNotificaciones?.createNotificationChannel(canal)
        }
    }

    private fun mostrarnoti(nombreAlbum: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                pendingNombreAlbum = nombreAlbum
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    CODIGO_PERMISO
                )
                return
            }

            val notificacion = NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(R.drawable.ic_favorite_filled)
                .setContentTitle("Favorito Guardado")
                .setContentText("Buena elección, $nombreAlbum se ha guardado en tus favoritos.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            if (verificarPermisoNotificacion()) {
                NotificationManagerCompat.from(this).notify(NOTIFICACION_ID, notificacion)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun mostrarnotiEliminado() {
        try {
            if (!verificarPermisoNotificacion()) return

            val notificacion = NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(R.drawable.ic_favorite_border)
                .setContentTitle("Eliminado de Favoritos")
                .setContentText("Se eliminó de tus favoritos.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(this).notify(NOTIFICACION_ELIMINADO_ID, notificacion)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun mostrarnotiResena(titulo: String, mensaje: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    CODIGO_PERMISO
                )
                return
            }

            val notificacion = NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(R.drawable.ic_favorite_filled)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            if (verificarPermisoNotificacion()) {
                NotificationManagerCompat.from(this).notify(NOTIFICACION_RESENA_ID, notificacion)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun verificarPermisoNotificacion(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CODIGO_PERMISO) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pendingNombreAlbum?.let { nombre ->
                    mostrarnoti(nombre)
                    pendingNombreAlbum = null
                }
            } else {
                Toast.makeText(this, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
