package com.umg.combustiblegt

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private val fileName = "datos_combustible_v3.txt"
    private lateinit var historialRegular: TextView
    private lateinit var historialSuper: TextView
    private lateinit var historialDiesel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Contenedor con Scroll para que el contenido sea accesible
        val scrollView = ScrollView(this)
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }
        scrollView.addView(mainLayout)

        val titulo = TextView(this).apply {
            text = "Gasolinera Zacapa"
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 30)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }

        // Selección de tipo
        val labelTipo = TextView(this).apply { text = "Tipo de combustible:" }
        val spinner = Spinner(this)
        val opciones = arrayOf("Gasolina Regular", "Gasolina Super", "Diesel")
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opciones)

        // Precio
        val precio = EditText(this).apply {
            hint = "Precio por galón (Q)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        // Fecha
        val fecha = EditText(this).apply {
            hint = "Fecha (ej: 25/10/2023)"
        }

        // Comentario (Motivo de subida)
        val comentario = EditText(this).apply {
            hint = "Motivo del cambio / Comentario"
            minLines = 2
        }

        val btnGuardar = Button(this).apply {
            text = "Guardar Registro"
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setTextColor(Color.WHITE)
        }

        // Secciones de Historial
        val sectionRegular = createSectionTitle("HISTORIAL REGULAR", Color.BLUE)
        historialRegular = TextView(this).apply { textSize = 14f }

        val sectionSuper = createSectionTitle("HISTORIAL SUPER", Color.RED)
        historialSuper = TextView(this).apply { textSize = 14f }

        val sectionDiesel = createSectionTitle("HISTORIAL DIESEL", Color.parseColor("#333333"))
        historialDiesel = TextView(this).apply { textSize = 14f }

        // Agregar todo al layout
        mainLayout.addView(titulo)
        mainLayout.addView(labelTipo)
        mainLayout.addView(spinner)
        mainLayout.addView(precio)
        mainLayout.addView(fecha)
        mainLayout.addView(comentario)
        mainLayout.addView(btnGuardar)
        
        mainLayout.addView(sectionRegular)
        mainLayout.addView(historialRegular)
        mainLayout.addView(sectionSuper)
        mainLayout.addView(historialSuper)
        mainLayout.addView(sectionDiesel)
        mainLayout.addView(historialDiesel)

        setContentView(scrollView)

        btnGuardar.setOnClickListener {
            val tipo = spinner.selectedItem.toString()
            val precioVal = precio.text.toString()
            val fechaVal = fecha.text.toString()
            val comentarioVal = comentario.text.toString().ifEmpty { "Sin comentarios" }

            if (precioVal.isEmpty() || fechaVal.isEmpty()) {
                Toast.makeText(this, "Por favor, llene precio y fecha", Toast.LENGTH_SHORT).show()
            } else {
                guardarRegistro(tipo, precioVal, fechaVal, comentarioVal)
                Toast.makeText(this, "Guardado correctamente", Toast.LENGTH_SHORT).show()
                precio.text.clear()
                fecha.text.clear()
                comentario.text.clear()
                actualizarVistasHistorial()
            }
        }

        actualizarVistasHistorial()
    }

    private fun createSectionTitle(title: String, color: Int): TextView {
        return TextView(this).apply {
            text = "\n$title"
            textSize = 18f
            setTextColor(color)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 20, 0, 10)
        }
    }

    private fun guardarRegistro(tipo: String, precio: String, fecha: String, comentario: String) {
        val archivo = File(filesDir, fileName)
        // Guardamos en formato: Tipo|Fecha|Precio|Comentario
        val linea = "$tipo|$fecha|$precio|$comentario\n"
        archivo.appendText(linea)
    }

    private fun actualizarVistasHistorial() {
        val archivo = File(filesDir, fileName)
        if (!archivo.exists()) {
            val emptyMsg = "No hay registros"
            historialRegular.text = emptyMsg
            historialSuper.text = emptyMsg
            historialDiesel.text = emptyMsg
            return
        }

        val regularSB = StringBuilder()
        val superSB = StringBuilder()
        val dieselSB = StringBuilder()

        archivo.forEachLine { linea ->
            val partes = linea.split("|")
            if (partes.size >= 4) {
                val tipo = partes[0]
                val fecha = partes[1]
                val precio = partes[2]
                val comentario = partes[3]

                val item = "📅 $fecha - 💰 Q$precio\n💬 $comentario\n--------------------------\n"

                when (tipo) {
                    "Gasolina Regular" -> regularSB.append(item)
                    "Gasolina Super" -> superSB.append(item)
                    "Diesel" -> dieselSB.append(item)
                }
            }
        }

        historialRegular.text = if (regularSB.isEmpty()) "No hay registros" else regularSB.toString()
        historialSuper.text = if (superSB.isEmpty()) "No hay registros" else superSB.toString()
        historialDiesel.text = if (dieselSB.isEmpty()) "No hay registros" else dieselSB.toString()
    }
}
