package com.fan.teclado

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.*
import android.widget.*
import java.io.File

class VistaTeclado(c: Context, private val tecla: (String) -> Unit) : LinearLayout(c) {
    private val prefs = c.getSharedPreferences("fondo", Context.MODE_PRIVATE)
    private var foto: Bitmap? = null
    private var mayus = false
    private var simbolos = false
    private var emojis = false
    private val reloj = Handler(Looper.getMainLooper())
    private val acentos = mapOf("a" to "á", "e" to "é", "i" to "í", "o" to "ó", "u" to "ú")
    private val pistas = "qwertyuiopasdfghjklñzxcvbnm".map { it.toString() }.zip("%\\|=[]<>{}@#\$_&-+()/*\"':;!?".map { it.toString() }).toMap()
    var valores = listOf("zoom", "x", "y", "oscuro", "blur", "alfa")
        .associateWith { prefs.getInt(it, mapOf("x" to 50, "y" to 50, "oscuro" to 30, "alfa" to 70)[it] ?: 0) }.toMutableMap()

    init { orientation = VERTICAL; setWillNotDraw(false); cargar(); dibujarTeclas() }

    fun cargar() {
        val f = File(context.filesDir, "fondo.img")
        foto = if (!f.exists()) null else {
            val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(f.path, o)
            o.inSampleSize = 1
            while (maxOf(o.outWidth, o.outHeight) / o.inSampleSize > 2000) o.inSampleSize *= 2
            o.inJustDecodeBounds = false
            BitmapFactory.decodeFile(f.path, o)
        }
        invalidate()
    }

    fun guardar() = prefs.edit().apply { valores.forEach { putInt(it.key, it.value) } }.apply()

    private fun v(k: String) = valores[k]!!

    override fun onDraw(c: Canvas) {
        c.drawColor(Color.rgb(150, 101, 115))
        val b = foto ?: return
        val escala = maxOf(width / b.width.toFloat(), height / b.height.toFloat()) * (1 + v("zoom") / 50f)
        val m = Matrix()
        m.setScale(escala, escala)
        m.postTranslate((width - b.width * escala) * v("x") / 100f, (height - b.height * escala) * v("y") / 100f)
        val p = Paint(Paint.FILTER_BITMAP_FLAG)
        if (v("blur") == 0) c.drawBitmap(b, m, p) else {
            // Desenfoque: dibujar en pequeño y volver a ampliar
            val d = 1 + v("blur") / 5f
            val mini = Bitmap.createBitmap(maxOf(1, (width / d).toInt()), maxOf(1, (height / d).toInt()), Bitmap.Config.ARGB_8888)
            m.postScale(1 / d, 1 / d)
            Canvas(mini).drawBitmap(b, m, p)
            c.drawBitmap(mini, null, Rect(0, 0, width, height), p)
        }
        c.drawColor(Color.argb(v("oscuro") * 255 / 100, 0, 0, 0))
    }

    private lateinit var barra: LinearLayout
    private fun px(n: Int) = (n * resources.displayMetrics.density).toInt()

    fun dibujarTeclas() {
        removeAllViews()
        barra = LinearLayout(context)
        barra.setBackgroundColor(Color.argb(60, 0, 0, 0))
        addView(barra, LayoutParams(LayoutParams.MATCH_PARENT, px(42)))
        barraNormal()
        val filas = when {
            emojis -> listOf("😀 😂 🤣 😊 😍 😘 😎 🤔", "😢 😭 😡 😴 🥳 😅 🙄 😉", "👍 👎 👏 🙏 💪 👌 🤝 👋", "❤️ 💔 🔥 ✨ 🎉 ✅ ❌ ⭐").map { it.split(" ") }
            simbolos -> listOf("1234567890", "@#$%&-+()/", "*\"':;!?¿¡ü", "_=€[]{}<>\\|").map { f -> f.map { it.toString() } }
            else -> listOf("1234567890", "qwertyuiop", "asdfghjklñ", "zxcvbnm").map { f -> f.map { if (mayus) it.uppercase() else it.toString() } }
        }
        filas.forEachIndexed { i, f ->
            val t = f.toMutableList()
            if (i == 3 && !emojis) { if (!simbolos) t.add(0, "⇧"); t.add("⌫") }
            fila(t)
        }
        fila(if (emojis) listOf("ABC", "espacio", "⌫", "⏎") else listOf(if (simbolos) "ABC" else "?123", ",", "☺", "espacio", ".", "⏎"))
    }

    private fun boton(texto: String, accion: () -> Unit) {
        barra.addView(TextView(context).apply {
            text = texto; textSize = 20f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            setOnClickListener { accion() }
        }, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
    }

    private fun barraNormal() {
        barra.removeAllViews()
        listOf("▦" to "cambiar", "🎨" to "ajustes", "📋" to "pegar", "⚙\uFE0E" to "ajustes", "💨" to "fan")
            .forEach { (icono, id) -> boton(icono) { tecla(id) } }
    }

    private fun fila(teclas: List<String>) {
        val l = LinearLayout(context)
        for (t in teclas) {
            val caja = FrameLayout(context)
            val b = TextView(context)
            b.text = when (t) { "espacio" -> "Español"; "⏎" -> "↵"; else -> t }
            b.gravity = Gravity.CENTER; b.setTextColor(Color.WHITE)
            b.textSize = if (t == "espacio" || t == "?123" || t == "ABC") 16f else 24f
            val alfa = v("alfa") * if (t in listOf("⇧", "⌫", ",", ".", "?123", "ABC")) 1 else 2
            b.background = GradientDrawable().apply {
                cornerRadius = px(if (t == "⏎" || t == "?123") 24 else 7).toFloat()
                setColor(if (t == "⏎") Color.rgb(94, 151, 246) else Color.argb(alfa / 2, 255, 255, 255))
            }
            caja.addView(b, FrameLayout.LayoutParams(-1, -1))
            val pista = if (simbolos || emojis) null else pistas[t.lowercase()]
            if (pista != null) caja.addView(TextView(context).apply {
                text = pista; textSize = 10f; setTextColor(Color.WHITE); setPadding(0, px(2), px(4), 0)
            }, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END))
            val peso = when (t) { "espacio" -> 4f; "⇧", "⌫", "⏎", "?123", "ABC" -> 1.5f; else -> 1f }
            l.addView(caja, LayoutParams(0, px(46), peso).apply { setMargins(px(2), px(4), px(2), px(4)) })
            b.setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                when (t) {
                    "⇧" -> { mayus = !mayus; dibujarTeclas() }
                    "?123" -> { simbolos = true; mayus = false; dibujarTeclas() }
                    "☺" -> { emojis = true; dibujarTeclas() }
                    "ABC" -> { simbolos = false; emojis = false; dibujarTeclas() }
                    else -> { tecla(t); if (mayus && t.length == 1 && t[0].isLetter()) { mayus = false; dibujarTeclas() } }
                }
            }
            if (pista != null) b.setOnLongClickListener {
                val a = acentos[t.lowercase()]
                if (a == null) tecla(pista) else {
                    // Vocales: elegir en la barra entre tilde y símbolo
                    barra.removeAllViews()
                    listOf(if (mayus) a.uppercase() else a, pista).forEach { op -> boton(op) { tecla(op); barraNormal() } }
                }
                true
            }
            if (t == "⌫") {
                val repetir = object : Runnable { override fun run() { tecla("⌫"); reloj.postDelayed(this, 60) } }
                b.setOnTouchListener { _, e ->
                    if (e.action == MotionEvent.ACTION_DOWN) { tecla("⌫"); reloj.postDelayed(repetir, 400) }
                    if (e.action == MotionEvent.ACTION_UP || e.action == MotionEvent.ACTION_CANCEL) reloj.removeCallbacks(repetir)
                    true
                }
            }
        }
        addView(l)
    }
}
