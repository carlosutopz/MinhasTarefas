package com.example.minhastarefas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.minhastarefas.data.TarefaRepositorio
import com.example.minhastarefas.model.Prioridade
import com.example.minhastarefas.model.Tarefa
import java.text.SimpleDateFormat
import java.util.Locale

class TarefasViewModel(application: Application) : AndroidViewModel(application) {
    private val repositorio = TarefaRepositorio(application)

    private val _tarefas = MutableLiveData<List<Tarefa>>(repositorio.carregar())
    val tarefas: LiveData<List<Tarefa>> = _tarefas

    private val listaAtual: List<Tarefa> get() = _tarefas.value ?: emptyList()

    // Listener do Firebase: atualiza a tela sempre que o banco muda
    private val listenerFirebase = repositorio.ouvirMudancas { lista -> _tarefas.value = lista }

    override fun onCleared() {
        super.onCleared()
        repositorio.pararDeOuvir(listenerFirebase)
    }

    fun recarregar() {
        _tarefas.value = repositorio.carregar()
    }

    fun pendentes(lista: List<Tarefa>) = lista.filter { !it.concluida }
    fun concluidas(lista: List<Tarefa>) = lista.filter { it.concluida }

    fun proximas(lista: List<Tarefa>) =
        pendentes(lista).sortedBy { converterData(it.dataVencimento) }.take(3)

    fun progresso(lista: List<Tarefa>): Int =
        if (lista.isEmpty()) 0 else concluidas(lista).size * 100 / lista.size

    fun buscarPorId(id: Long): Tarefa? = listaAtual.find { it.id == id }

    fun adicionar(
        titulo: String, descricao: String, data: String,
        categoria: String, prioridade: Prioridade
    ) {
        val nova = Tarefa(
            id = System.currentTimeMillis(),
            titulo = titulo.trim(),
            descricao = descricao.trim(),
            dataVencimento = data,
            categoria = categoria,
            prioridade = prioridade
        )
        atualizarLista(listaAtual + nova)
    }

    fun editar(tarefaEditada: Tarefa) {
        atualizarLista(listaAtual.map { if (it.id == tarefaEditada.id) tarefaEditada else it })
    }

    fun alternarConcluida(id: Long) {
        atualizarLista(listaAtual.map { if (it.id == id) it.copy(concluida = !it.concluida) else it })
    }

    fun excluir(id: Long) {
        atualizarLista(listaAtual.filter { it.id != id })
    }

    private fun atualizarLista(novaLista: List<Tarefa>) {
        _tarefas.value = novaLista
        repositorio.salvar(novaLista)
    }

    fun validar(
        titulo: String, data: String, categoria: String, prioridade: Prioridade?
    ): Map<String, String> {
        val erros = mutableMapOf<String, String>()
        if (titulo.isBlank()) erros["titulo"] = "Informe um título"
        else if (titulo.trim().length < 3) erros["titulo"] = "O título precisa ter pelo menos 3 letras"
        if (data.isBlank()) erros["data"] = "Escolha a data de vencimento"
        else if (converterData(data) == null) erros["data"] = "Data inválida (use DD/MM/AAAA)"
        if (categoria.isBlank()) erros["categoria"] = "Selecione uma categoria"
        if (prioridade == null) erros["prioridade"] = "Escolha a prioridade"
        return erros
    }

    private fun converterData(texto: String): Long? {
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formato.isLenient = false
        return try { formato.parse(texto)?.time } catch (e: Exception) { null }
    }
}
