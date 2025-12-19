package com.hydroplant.app.data.repository

import com.hydroplant.app.data.local.CultivoDao
import com.hydroplant.app.data.model.Cultivo
import com.hydroplant.app.data.remote.HydroApiService

class CultivoRepository(private val dao: CultivoDao, private val api: HydroApiService) {

    suspend fun obtenerCultivos(userId: Long): List<Cultivo> {
        // REGLA: Si es invitado (-1), cargar solo de la base de datos local
        if (userId == -1L) {
            return dao.getCultivosByUser(userId)
        }

        // Si es usuario registrado, intentar descargar de la nube
        return try {
            val remotos = api.getCultivos(userId)
            val listaVerde = remotos.map { it.copy(isSynced = true) }
            listaVerde.forEach { dao.insert(it) }
            listaVerde
        } catch (e: Exception) {
            dao.getCultivosByUser(userId)
        }
    }

    suspend fun guardarCultivo(cultivo: Cultivo) {
        // REGLA: Invitados NO tocan el backend, guardamos directo en local con synced=false
        if (cultivo.usuarioId == -1L) {
            dao.insert(cultivo.copy(isSynced = false))
            return
        }

        try {
            val respuesta = api.crearCultivo(cultivo)
            val actualizado = respuesta.copy(localId = cultivo.localId, isSynced = true)
            dao.insert(actualizado)
        } catch (e: Exception) {
            dao.insert(cultivo.copy(isSynced = false))
        }
    }

    suspend fun actualizarCultivo(cultivo: Cultivo) {
        // Invitados solo local
        if (cultivo.usuarioId == -1L) {
            dao.update(cultivo)
            return
        }

        if (cultivo.remoteId != null) {
            try {
                val respuesta = api.actualizarCultivo(cultivo.remoteId, cultivo)
                dao.update(respuesta.copy(localId = cultivo.localId, isSynced = true))
            } catch (e: Exception) {
                dao.update(cultivo.copy(isSynced = false))
            }
        } else {
            dao.update(cultivo.copy(isSynced = false))
        }
    }

    suspend fun eliminarCultivo(cultivo: Cultivo) {
        // Solo intentamos borrar de internet si NO es invitado
        if (cultivo.usuarioId != -1L && cultivo.remoteId != null) {
            try { api.eliminarCultivo(cultivo.remoteId) } catch (e: Exception) {}
        }
        dao.deleteByLocalId(cultivo.localId)
    }
}