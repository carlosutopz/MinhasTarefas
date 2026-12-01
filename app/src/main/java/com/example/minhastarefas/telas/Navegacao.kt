package com.example.minhastarefas.telas

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.minhastarefas.R

const val EXTRA_ID_TAREFA = "id_tarefa"

fun abrirTarefa(context: Context, id: Long) {
    val intent = Intent(context, NovaTarefaActivity::class.java)
    intent.putExtra(EXTRA_ID_TAREFA, id)
    context.startActivity(intent)
}

fun configurarBarraInferior(activity: Activity, abaAtual: Int) {
    val abas = listOf(R.id.aba_inicio, R.id.aba_tarefas, R.id.aba_calendario, R.id.aba_desempenho)

    for (idAba in abas) {
        val aba = activity.findViewById<LinearLayout>(idAba)
        val texto = aba.getChildAt(1) as TextView
        val selecionada = (idAba == abaAtual)

        aba.isSelected = selecionada
        texto.setTypeface(null, if (selecionada) Typeface.BOLD else Typeface.NORMAL)

        aba.setOnClickListener {
            when (idAba) {
                abaAtual -> {}
                R.id.aba_inicio -> abrirAba(activity, MainActivity::class.java)
                R.id.aba_tarefas -> abrirAba(activity, TarefasActivity::class.java)
                else -> Toast.makeText(activity, "${texto.text}: tela em construção", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

private fun abrirAba(activity: Activity, destino: Class<*>) {
    val intent = Intent(activity, destino)
    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
    activity.startActivity(intent)
}

fun aplicarMargensDoSistema(raiz: View, incluirTeclado: Boolean = false) {
    ViewCompat.setOnApplyWindowInsetsListener(raiz) { view, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
        val baixo = if (incluirTeclado) maxOf(barras.bottom, teclado.bottom) else barras.bottom
        view.setPadding(barras.left, barras.top, barras.right, baixo)
        WindowInsetsCompat.CONSUMED
    }
}
