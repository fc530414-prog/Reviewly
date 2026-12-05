package com.example.reviewly

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.reviewly.model.Resena
import com.example.reviewly.model.albumfav

class Databasehelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABSE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        private const val DATABSE_NAME = "music.db"
        private const val DATABASE_VERSION = 6

        // Usuarios
        private const val TABLE_USUARIOS = "usuarios"
        private const val COL_ID = "id"
        private const val COL_NOMBRE = "nombre"
        private const val COL_CORREO = "correo"
        private const val COL_CONTRASEÑA = "contraseña"

        // Favoritos
        private const val TABLE_FAVORITOS = "favoritos"
        private const val COL_ID_FAVORITO = "id"
        private const val COL_ALBUM_ID = "album_id"
        private const val COL_NOMBRE_ALUBM = "nombre_album"
        private const val COL_ARTISTA = "artista"
        private const val COL_GENERO = "genero"
        private const val COL_CANCIONES = "num_canciones"
        private const val COL_FECHA = "fecha"
        private const val COL_IMAGEN = "imagen"
        private const val COL_DESCRIPCION = "descripcion"
        private const val COL_TIPO_MEDIA = "tipo_media"

        // Reseñas
        private const val TABLE_RESENAS = "resenas"
        private const val COL_ID_RESENA = "id"
        private const val COL_ITEM_ID = "item_id"
        private const val COL_RATING = "rating"
        private const val COL_COMENTARIO = "comentario"
        private const val COL_FECHA_MODIFICACION = "fecha_modificacion"

        // Próximos a ver
        private const val TABLE_PROXIMOS = "proximos"
        private const val COL_ID_PROXIMO = "id"

        private const val CREATE_TABLE_USUARIOS = """
            CREATE TABLE $TABLE_USUARIOS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOMBRE TEXT NOT NULL,
                $COL_CORREO TEXT NOT NULL,
                $COL_CONTRASEÑA TEXT NOT NULL
            )
        """

        private const val CREATE_TABLE_FAVORITOS = """
            CREATE TABLE $TABLE_FAVORITOS (
                $COL_ID_FAVORITO INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ALBUM_ID INTEGER UNIQUE NOT NULL,
                $COL_NOMBRE_ALUBM TEXT NOT NULL,
                $COL_ARTISTA TEXT, 
                $COL_GENERO TEXT,
                $COL_CANCIONES INTEGER,
                $COL_FECHA TEXT,
                $COL_IMAGEN TEXT,
                $COL_DESCRIPCION TEXT,
                $COL_TIPO_MEDIA TEXT
            )
        """

        private const val CREATE_TABLE_RESENAS = """
            CREATE TABLE $TABLE_RESENAS (
                $COL_ID_RESENA INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ITEM_ID INTEGER UNIQUE NOT NULL,
                $COL_RATING REAL NOT NULL,
                $COL_COMENTARIO TEXT NOT NULL,
                $COL_FECHA_MODIFICACION TEXT
            )
        """

        private const val CREATE_TABLE_PROXIMOS = """
            CREATE TABLE $TABLE_PROXIMOS (
                $COL_ID_PROXIMO INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ALBUM_ID INTEGER UNIQUE NOT NULL,
                $COL_NOMBRE_ALUBM TEXT NOT NULL,
                $COL_ARTISTA TEXT, 
                $COL_GENERO TEXT,
                $COL_CANCIONES INTEGER,
                $COL_FECHA TEXT,
                $COL_IMAGEN TEXT,
                $COL_DESCRIPCION TEXT,
                $COL_TIPO_MEDIA TEXT
            )
        """
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(CREATE_TABLE_USUARIOS)
        db?.execSQL(CREATE_TABLE_FAVORITOS)
        db?.execSQL(CREATE_TABLE_RESENAS)
        db?.execSQL(CREATE_TABLE_PROXIMOS)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 3) {
            db?.execSQL(CREATE_TABLE_FAVORITOS)
        }
        if (oldVersion < 5) {
            try {
                db?.execSQL("ALTER TABLE $TABLE_FAVORITOS ADD COLUMN $COL_DESCRIPCION TEXT DEFAULT ''")
            } catch (_: Exception) {}
            try {
                db?.execSQL("ALTER TABLE $TABLE_FAVORITOS ADD COLUMN $COL_TIPO_MEDIA TEXT DEFAULT ''")
            } catch (_: Exception) {}
            try {
                db?.execSQL(CREATE_TABLE_RESENAS)
            } catch (_: Exception) {}
        }
        if (oldVersion < 6) {
            try {
                db?.execSQL(CREATE_TABLE_PROXIMOS)
            } catch (_: Exception) {}
        }
    }

    fun registrarUsuario(nombre: String, correo: String, password: String): Boolean {
        val db = writableDatabase
        return try {
            val datos = ContentValues().apply {
                put(COL_NOMBRE, nombre)
                put(COL_CORREO, correo)
                put(COL_CONTRASEÑA, password)
            }
            val resultado = db.insert(TABLE_USUARIOS, null, datos)
            resultado != -1L
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun validarUsuario(correo: String, password: String): Boolean {
        val db = readableDatabase
        return try {
            val cursor = db.rawQuery(
                "SELECT * FROM $TABLE_USUARIOS WHERE $COL_CORREO = ? AND $COL_CONTRASEÑA = ?",
                arrayOf(correo, password)
            )
            val existe = cursor.count > 0
            cursor.close()
            existe
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun iniciarSesion(correo: String, password: String): Boolean {
        return validarUsuario(correo, password)
    }

    fun guardarAlbumFavoritos(
        albumId: Long,
        nombreAlbum: String,
        artista: String,
        genero: String,
        canciones: Int,
        fecha: String,
        imagen: String,
        descripcion: String = "",
        tipoMedia: String = ""
    ): Boolean {
        val db = writableDatabase
        return try {
            val valores = ContentValues().apply {
                put(COL_ALBUM_ID, albumId)
                put(COL_NOMBRE_ALUBM, nombreAlbum)
                put(COL_ARTISTA, artista)
                put(COL_GENERO, genero)
                put(COL_CANCIONES, canciones)
                put(COL_FECHA, fecha)
                put(COL_IMAGEN, imagen)
                put(COL_DESCRIPCION, descripcion)
                put(COL_TIPO_MEDIA, tipoMedia)
            }

            val resultado = db.insertWithOnConflict(
                TABLE_FAVORITOS,
                null,
                valores,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            resultado != -1L
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun eliminaralbumfavorito(albumId: Long): Boolean {
        val db = writableDatabase
        return try {
            val filasAfectadas = db.delete(
                TABLE_FAVORITOS,
                "$COL_ALBUM_ID = ?",
                arrayOf(albumId.toString())
            )
            filasAfectadas > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun existealbumfavorito(albumId: Long): Boolean {
        val db = readableDatabase
        return try {
            val cursor = db.rawQuery(
                "SELECT $COL_ALBUM_ID FROM $TABLE_FAVORITOS WHERE $COL_ALBUM_ID = ?",
                arrayOf(albumId.toString())
            )
            val existe = cursor.moveToFirst()
            cursor.close()
            existe
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun obteneralbumesfav(): List<albumfav> {
        val lista = mutableListOf<albumfav>()
        val db = readableDatabase
        try {
            val cursor = db.rawQuery("SELECT * FROM $TABLE_FAVORITOS", null)

            if (cursor.moveToFirst()) {
                val colDescIdx = cursor.getColumnIndex(COL_DESCRIPCION)
                val colTipoIdx = cursor.getColumnIndex(COL_TIPO_MEDIA)

                do {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID_FAVORITO))
                    val albumid = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ALBUM_ID))
                    val nombreAlbum = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE_ALUBM))
                    val artista = cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTISTA))
                    val genero = cursor.getString(cursor.getColumnIndexOrThrow(COL_GENERO))
                    val canciones = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CANCIONES))
                    val fecha = cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA))
                    val imagen = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGEN))
                    val descripcion = if (colDescIdx != -1) cursor.getString(colDescIdx) ?: "" else ""
                    val tipoMedia = if (colTipoIdx != -1) cursor.getString(colTipoIdx) ?: "" else ""

                    val album = albumfav(
                        id = id,
                        albumid = albumid,
                        nombreAlbum = nombreAlbum,
                        artista = artista ?: "",
                        genero = genero ?: "",
                        canciones = canciones,
                        fecha = fecha ?: "",
                        imagen = imagen ?: "",
                        descripcion = descripcion,
                        tipoMedia = tipoMedia
                    )
                    lista.add(album)
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            db.close()
        }
        return lista
    }

    // --- MÉTODOS PARA PRÓXIMOS A VER ---

    fun guardarProximo(
        albumId: Long,
        nombreAlbum: String,
        artista: String,
        genero: String,
        canciones: Int,
        fecha: String,
        imagen: String,
        descripcion: String = "",
        tipoMedia: String = ""
    ): Boolean {
        val db = writableDatabase
        return try {
            val valores = ContentValues().apply {
                put(COL_ALBUM_ID, albumId)
                put(COL_NOMBRE_ALUBM, nombreAlbum)
                put(COL_ARTISTA, artista)
                put(COL_GENERO, genero)
                put(COL_CANCIONES, canciones)
                put(COL_FECHA, fecha)
                put(COL_IMAGEN, imagen)
                put(COL_DESCRIPCION, descripcion)
                put(COL_TIPO_MEDIA, tipoMedia)
            }

            val resultado = db.insertWithOnConflict(
                TABLE_PROXIMOS,
                null,
                valores,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            resultado != -1L
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun eliminarProximo(albumId: Long): Boolean {
        val db = writableDatabase
        return try {
            val filasAfectadas = db.delete(
                TABLE_PROXIMOS,
                "$COL_ALBUM_ID = ?",
                arrayOf(albumId.toString())
            )
            filasAfectadas > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun existeProximo(albumId: Long): Boolean {
        val db = readableDatabase
        return try {
            val cursor = db.rawQuery(
                "SELECT $COL_ALBUM_ID FROM $TABLE_PROXIMOS WHERE $COL_ALBUM_ID = ?",
                arrayOf(albumId.toString())
            )
            val existe = cursor.moveToFirst()
            cursor.close()
            existe
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun obtenerProximos(): List<albumfav> {
        val lista = mutableListOf<albumfav>()
        val db = readableDatabase
        try {
            val cursor = db.rawQuery("SELECT * FROM $TABLE_PROXIMOS", null)

            if (cursor.moveToFirst()) {
                val colDescIdx = cursor.getColumnIndex(COL_DESCRIPCION)
                val colTipoIdx = cursor.getColumnIndex(COL_TIPO_MEDIA)

                do {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID_PROXIMO))
                    val albumid = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ALBUM_ID))
                    val nombreAlbum = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE_ALUBM))
                    val artista = cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTISTA))
                    val genero = cursor.getString(cursor.getColumnIndexOrThrow(COL_GENERO))
                    val canciones = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CANCIONES))
                    val fecha = cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA))
                    val imagen = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGEN))
                    val descripcion = if (colDescIdx != -1) cursor.getString(colDescIdx) ?: "" else ""
                    val tipoMedia = if (colTipoIdx != -1) cursor.getString(colTipoIdx) ?: "" else ""

                    val album = albumfav(
                        id = id,
                        albumid = albumid,
                        nombreAlbum = nombreAlbum,
                        artista = artista ?: "",
                        genero = genero ?: "",
                        canciones = canciones,
                        fecha = fecha ?: "",
                        imagen = imagen ?: "",
                        descripcion = descripcion,
                        tipoMedia = tipoMedia
                    )
                    lista.add(album)
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            db.close()
        }
        return lista
    }

    private fun existeResenaInterna(db: SQLiteDatabase, itemId: Long): Boolean {
        val cursor = db.rawQuery(
            "SELECT $COL_ID_RESENA FROM $TABLE_RESENAS WHERE $COL_ITEM_ID = ?",
            arrayOf(itemId.toString())
        )
        val existe = cursor.moveToFirst()
        cursor.close()
        return existe
    }

    fun guardarOActualizarResena(itemId: Long, rating: Float, comentario: String): Boolean {
        val db = writableDatabase
        return try {
            val fechaActual = System.currentTimeMillis().toString()
            val yaExiste = existeResenaInterna(db, itemId)

            val valores = ContentValues().apply {
                put(COL_ITEM_ID, itemId)
                put(COL_RATING, rating)
                put(COL_COMENTARIO, comentario)
                put(COL_FECHA_MODIFICACION, fechaActual)
            }

            db.insertWithOnConflict(
                TABLE_RESENAS,
                null,
                valores,
                SQLiteDatabase.CONFLICT_REPLACE
            )

            !yaExiste
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun existeResena(itemId: Long): Boolean {
        val db = readableDatabase
        return try {
            existeResenaInterna(db, itemId)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }

    fun obtenerResena(itemId: Long): Resena? {
        val db = readableDatabase
        var resena: Resena? = null
        try {
            val cursor = db.rawQuery(
                "SELECT * FROM $TABLE_RESENAS WHERE $COL_ITEM_ID = ?",
                arrayOf(itemId.toString())
            )
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID_RESENA))
                val rating = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_RATING))
                val comentario = cursor.getString(cursor.getColumnIndexOrThrow(COL_COMENTARIO))
                val fecha = cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA_MODIFICACION))
                resena = Resena(id, itemId, rating, comentario, fecha ?: "")
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            db.close()
        }
        return resena
    }
}
