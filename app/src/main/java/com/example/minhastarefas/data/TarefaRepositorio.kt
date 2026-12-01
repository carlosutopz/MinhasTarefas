package com.example.minhastarefas.data

import android.content.Context
import com.example.minhastarefas.model.Prioridade
import com.example.minhastarefas.model.Tarefa
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TarefaRepositorio(context: Context) {
    private val prefs = context.getSharedPreferences("tarefas_prefs", Context.MODE_PRIVATE)

    fun carregar(): List<Tarefa> {
        val json = prefs.getString(CHAVE_LISTA, null) ?: return tarefasDeExemplo()
        val array = JSONArray(json)
        val lista = mutableListOf<Tarefa>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            lista.add(
                Tarefa(
                    id = obj.getLong("id"),
                    titulo = obj.getString("titulo"),
                    descricao = obj.optString("descricao", ""),
                    dataVencimento = obj.optString("dataVencimento", ""),
                    categoria = obj.optString("categoria", ""),
                    prioridade = Prioridade.valueOf(obj.getString("prioridade")),
                    concluida = obj.optBoolean("concluida", false)
                )
            )
        }
        return lista
    }

    fun salvar(tarefas: List<Tarefa>) {
        val array = JSONArray()
        tarefas.forEach { t ->
            array.put(
                JSONObject()
                    .put("id", t.id)
                    .put("titulo", t.titulo)
                    .put("descricao", t.descricao)
                    .put("dataVencimento", t.dataVencimento)
                    .put("categoria", t.categoria)
                    .put("prioridade", t.prioridade.name)
                    .put("concluida", t.concluida)
            )
        }
        prefs.edit().putString(CHAVE_LISTA, array.toString()).apply()
    }

    private fun tarefasDeExemplo(): List<Tarefa> {
        val hoje = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        return listOf(
            Tarefa(1, "Estudar matemática", "Capítulo 3 e exercícios", hoje, "Estudos", Prioridade.ALTA),
            Tarefa(2, "Ler 30 min", "", hoje, "Pessoal", Prioridade.MEDIA),
            Tarefa(3, "Treinar", "Academia", hoje, "Saúde", Prioridade.ALTA),
            Tarefa(4, "Organizar o quarto", "", hoje, "Casa", Prioridade.BAIXA),
            Tarefa(5, "Trabalhar no projeto", "", hoje, "Trabalho", Prioridade.MEDIA, concluida = true)
        )
    }

    companion object {
        private const val CHAVE_LISTA = "lista_tarefas"
    }
}
