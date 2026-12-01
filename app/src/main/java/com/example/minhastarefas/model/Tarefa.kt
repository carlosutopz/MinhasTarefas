package com.example.minhastarefas.model

data class Tarefa(
    val id: Long,
    val titulo: String,
    val descricao: String,
    val dataVencimento: String,
    val categoria: String,
    val prioridade: Prioridade,
    val concluida: Boolean = false
)

enum class Prioridade(val rotulo: String) {
    ALTA("Alta"),
    MEDIA("Média"),
    BAIXA("Baixa")
}

val CATEGORIAS = listOf("Estudos", "Saúde", "Casa", "Trabalho", "Pessoal")
