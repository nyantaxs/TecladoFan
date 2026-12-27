package com.fan.teclado

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.*
import java.io.File

class Ajustes : Activity() {
    private lateinit var vista: VistaTeclado

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 80, 24, 80) }
        fun boton(t: String, f: () -> Unit) = l.addView(Button(this).apply { text = t; setOnClickListener { f() } })
        boton("1. Activar teclado") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        boton("2. Elegir Teclado Fan") { getSystemService(InputMethodManager::class.java).showInputMethodPicker() }
        boton("Elegir imagen de fondo") {
            startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 1)
        }
        boton("Quitar fondo") { File(filesDir, "fondo.img").delete(); vista.cargar() }
        vista = VistaTeclado(this) {}
        l.addView(vista)
        mapOf("zoom" to "Zoom", "x" to "Mover horizontal", "y" to "Mover vertical",
            "oscuro" to "Oscurecer", "blur" to "Desenfocar", "alfa" to "Opacidad de teclas").forEach { (k, nombre) ->
            l.addView(TextView(this).apply { text = nombre })
            l.addView(SeekBar(this).apply {
                max = 100; progress = vista.valores[k]!!
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(b: SeekBar, p: Int, u: Boolean) {
                        vista.valores[k] = p; vista.dibujarTeclas(); vista.invalidate()
                    }
                    override fun onStartTrackingTouch(b: SeekBar) {}
                    override fun onStopTrackingTouch(b: SeekBar) {}
                })
            })
        }
        boton("Guardar") { vista.guardar(); Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show() }
        l.addView(EditText(this).apply { hint = "Prueba aquí el teclado" })
        setContentView(ScrollView(this).apply { addView(l) })
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(codigo: Int, resultado: Int, datos: Intent?) {
        val uri = datos?.data ?: return
        if (codigo != 1 || resultado != RESULT_OK) return
        contentResolver.openInputStream(uri)?.use { e -> File(filesDir, "fondo.img").outputStream().use { e.copyTo(it) } }
        vista.cargar()
    }
}
