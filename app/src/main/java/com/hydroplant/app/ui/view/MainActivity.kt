package com.hydroplant.app.ui.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.hydroplant.app.R

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        val fragmentCultivos = CultivosFragment()
        val fragmentGuia = GuiaFragment()
        val fragmentPerfil = PerfilFragment() // Instanciamos el nuevo fragmento

        // Mostrar Cultivos por defecto
        cargarFragmento(fragmentCultivos)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_cultivos -> {
                    cargarFragmento(fragmentCultivos)
                    true
                }
                R.id.nav_guia -> {
                    cargarFragmento(fragmentGuia)
                    true
                }
                // NUEVO CASO PARA PERFIL
                R.id.nav_perfil -> {
                    cargarFragmento(fragmentPerfil)
                    true
                }
                else -> false
            }
        }
    }

    private fun cargarFragmento(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}