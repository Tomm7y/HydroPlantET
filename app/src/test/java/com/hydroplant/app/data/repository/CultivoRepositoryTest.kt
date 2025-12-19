package com.hydroplant.app.data.repository

import com.hydroplant.app.data.local.CultivoDao
import com.hydroplant.app.data.model.Cultivo
import com.hydroplant.app.data.remote.HydroApiService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations

class CultivoRepositoryTest {

    // Simulamos (Mock) las dependencias para no usar base de datos ni red real
    @Mock
    lateinit var dao: CultivoDao

    @Mock
    lateinit var api: HydroApiService

    private lateinit var repository: CultivoRepository

    @Before
    fun setup() {
        // Inicializamos los Mocks antes de cada test
        MockitoAnnotations.openMocks(this)
        repository = CultivoRepository(dao, api)
    }

    @Test
    fun `obtenerCultivos descarga de API y guarda en DAO cuando hay exito`() = runBlocking {
        // GIVEN (Dado): Un escenario donde la API responde correctamente
        val userId = 1L
        // Creamos un cultivo tal cual viene de la API (isSynced = false por defecto)
        val cultivoApi = Cultivo(nombre = "Tomate", tipo = "Fruta", cantidad = 10, localId = 1, isSynced = false)
        val listaRemota = listOf(cultivoApi)

        // Configuramos el mock de la API para devolver esta lista
        `when`(api.getCultivos(userId)).thenReturn(listaRemota)

        // WHEN (Cuando): Llamamos al método del repositorio
        val resultado = repository.obtenerCultivos(userId)

        // THEN (Entonces):
        // 1. Verificamos que se haya llamado a dao.insert()
        // SOLUCIÓN ERROR: En vez de any(), verificamos el objeto exacto esperado (con isSynced = true)
        val cultivoEsperado = cultivoApi.copy(isSynced = true)
        verify(dao, atLeastOnce()).insert(cultivoEsperado)

        // 2. Verificamos que la lista devuelta tenga el tamaño correcto
        assertEquals(1, resultado.size)
        // 3. Verificamos que el sync sea true (lógica que agregamos antes)
        assertTrue(resultado[0].isSynced)
    }

    @Test
    fun `obtenerCultivos usa DAO local cuando la API falla`() = runBlocking {
        // GIVEN (Dado): Un escenario donde la API falla (sin internet)
        val userId = 1L
        `when`(api.getCultivos(userId)).thenThrow(RuntimeException("Error de red"))

        // Configuramos el mock del DAO para devolver datos locales
        val listaLocal = listOf(
            Cultivo(nombre = "Lechuga Local", tipo = "Verdura", cantidad = 5, localId = 2)
        )
        `when`(dao.getCultivosByUser(userId)).thenReturn(listaLocal)

        // WHEN (Cuando): Llamamos al método
        val resultado = repository.obtenerCultivos(userId)

        // THEN (Entonces):
        // 1. Verificamos que ante el error, llamó al DAO
        verify(dao).getCultivosByUser(userId)
        // 2. Verificamos que devolvió los datos locales
        assertEquals("Lechuga Local", resultado[0].nombre)
    }
}