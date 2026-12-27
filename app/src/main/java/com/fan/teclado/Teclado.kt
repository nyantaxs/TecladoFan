package com.fan.teclado

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo

class Teclado : InputMethodService() {
    override fun onCreateInputView(): View = VistaTeclado(this, ::pulsar)

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        setInputView(onCreateInputView()) // aplica el fondo guardado
    }

    private fun pulsar(t: String) {
        val ic = currentInputConnection ?: return
        when (t) {
            "cambiar" -> getSystemService(android.view.inputmethod.InputMethodManager::class.java).showInputMethodPicker()
            "pegar" -> ic.performContextMenuAction(android.R.id.paste)
            "ajustes" -> startActivity(android.content.Intent(this, Ajustes::class.java).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
            "fan" -> {
                ic.beginBatchEdit()
                ic.finishComposingText()
                ic.performContextMenuAction(android.R.id.selectAll)
                ic.commitText("", 1)
                ic.deleteSurroundingText(100000, 100000)
                ic.endBatchEdit()
            }
            "⌫" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            "⏎" -> if (!sendDefaultEditorAction(true)) sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            "espacio" -> ic.commitText(" ", 1)
            else -> ic.commitText(t, 1)
        }
    }
}
