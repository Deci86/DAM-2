package com.example.calculadoraprestamos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.calculadoraprestamos.ui.Calculadora
import com.example.calculadoraprestamos.ui.theme.CalculadoraPrestamoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculadoraPrestamoTheme {
                Scaffold(modifier = Modifier.fillMaxSize())
                {   innerPadding ->
                    Calculadora()
                }
            }
        }
    }
}
