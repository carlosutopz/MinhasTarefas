package com.example.minhastarefas.telas

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.minhastarefas.R
import com.example.minhastarefas.model.Tarefa

class TarefaAdapter(
    private val mostrarPrioridade: Boolean,
    private val aoMarcar: (Tarefa) -> Unit,
    private val aoAbrir: (Tarefa) -> Unit
) : RecyclerView.Adapter<TarefaAdapter.ViewHolder>() {
    private var itens: List<Tarefa> = emptyList()

    fun atualizar(novaLista: List<Tarefa>) {
        itens = novaLista
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val check: CheckBox = view.findViewById(R.id.checkConcluida)
        val titulo: TextView = view.findViewById(R.id.txtTitulo)
        val prioridade: TextView = view.findViewById(R.id.txtPrioridade)
        val abrir: ImageView = view.findViewById(R.id.btnAbrir)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tarefa, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tarefa = itens[position]
        val contexto = holder.itemView.context

        holder.titulo.text = tarefa.titulo

        if (tarefa.concluida) {
            holder.titulo.paintFlags = holder.titulo.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.titulo.setTextColor(contexto.getColor(R.color.cinza_texto))
        } else {
            holder.titulo.paintFlags = holder.titulo.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.titulo.setTextColor(contexto.getColor(R.color.preto))
        }

        holder.prioridade.visibility = if (mostrarPrioridade) View.VISIBLE else View.GONE
        holder.prioridade.text = tarefa.prioridade.rotulo

        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = tarefa.concluida
        holder.check.setOnCheckedChangeListener { _, _ -> aoMarcar(tarefa) }

        holder.itemView.setOnClickListener { aoAbrir(tarefa) }
        holder.abrir.setOnClickListener { aoAbrir(tarefa) }
    }

    override fun getItemCount() = itens.size
}
