package com.hydroplant.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable

@Entity(tableName = "cultivos_table")
data class Cultivo(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,   // ID interno del celular

    @SerializedName("id")
    val remoteId: Long? = null, // ID del servidor

    val nombre: String,
    val tipo: String,
    val cantidad: Int,
    val notas: String = "", // Valor por defecto para evitar errores al crear

    @ColumnInfo(typeAffinity = ColumnInfo.TEXT)
    val imagenBase64: String? = null,

    val usuarioId: Long = 1, // ID temporal para pruebas

    var isSynced: Boolean = false
) : Serializable