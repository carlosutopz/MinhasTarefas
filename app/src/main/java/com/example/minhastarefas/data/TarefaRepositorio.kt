package com.example.minhastarefas.data

import android.content.Context
import android.util.Log
import com.example.minhastarefas.model.Prioridade
import com.example.minhastarefas.model.Tarefa
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Guarda as tarefas no Firebase Realtime Database (nó "tarefas") e mantém
 * uma cópia local no SharedPreferences, para as telas abrirem na hora,
 * mesmo antes da resposta do Firebase ou sem internet.
 */
class TarefaRepositorio(context: Context) {
    private val prefs = context.getSharedPreferences("tarefas_prefs", Context.MODE_PRIVATE)

    // Inicialização do Firebase: referência ao nó "tarefas" do banco
    private val referencia: DatabaseReference =
        FirebaseDatabase.getInstance().getReference(NO_TAREFAS)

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
        salvarLocal(tarefas)
        salvarNoFirebase(tarefas)
    }

    // Escrita no banco: grava a lista inteira em "tarefas/<id>"
    private fun salvarNoFirebase(tarefas: List<Tarefa>) {
        val dados: Map<String, Map<String, Any>> = tarefas.associate { t ->
            t.id.toString() to mapOf(
                "id" to t.id,
                "titulo" to t.titulo,
                "descricao" to t.descricao,
                "dataVencimento" to t.dataVencimento,
                "categoria" to t.categoria,
                "prioridade" to t.prioridade.name,
                "concluida" to t.concluida
            )
        }
        referencia.setValue(dados)
            .addOnFailureListener { erro -> Log.w(TAG, "Falha ao gravar no Firebase", erro) }
    }

    // Leitura do banco: chama aoMudar sempre que os dados mudam no Firebase
    fun ouvirMudancas(aoMudar: (List<Tarefa>) -> Unit): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    // Banco ainda vazio: envia o que já existe no aparelho
                    val locais = carregar()
                    if (locais.isNotEmpty()) salvar(locais)
                    return
                }
                val lista = snapshot.children
                    .mapNotNull { filho -> lerTarefa(filho) }
                    .sortedBy { it.id }
                salvarLocal(lista)
                aoMudar(lista)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Leitura do Firebase cancelada: ${error.message}")
            }
        }
        referencia.addValueEventListener(listener)
        return listener
    }

    fun pararDeOuvir(listener: ValueEventListener) {
        referencia.removeEventListener(listener)
    }

    private fun lerTarefa(filho: DataSnapshot): Tarefa? {
        val id = filho.child("id").getValue(Long::class.java)
            ?: filho.key?.toLongOrNull() ?: return null
        val titulo = filho.child("titulo").getValue(String::class.java) ?: return null
        val prioridade = filho.child("prioridade").getValue(String::class.java)
            ?.let { nome -> Prioridade.entries.find { it.name == nome } }
            ?: Prioridade.MEDIA
        return Tarefa(
            id = id,
            titulo = titulo,
            descricao = filho.child("descricao").getValue(String::class.java) ?: "",
            dataVencimento = filho.child("dataVencimento").getValue(String::class.java) ?: "",
            categoria = filho.child("categoria").getValue(String::class.java) ?: "",
            prioridade = prioridade,
            concluida = filho.child("concluida").getValue(Boolean::class.java) ?: false
        )
    }

    private fun salvarLocal(tarefas: List<Tarefa>) {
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
        private const val NO_TAREFAS = "tarefas"
        private const val TAG = "TarefaRepositorio"
    }
}
