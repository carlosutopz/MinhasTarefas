package com.example.minhastarefas.telas

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.minhastarefas.R
import com.example.minhastarefas.model.Tarefa
import com.example.minhastarefas.viewmodel.TarefasViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.progressindicator.LinearProgressIndicator

class MainActivity : AppCompatActivity() {
    private val vm: TarefasViewModel by viewModels()

    private lateinit var txtContador: TextView
    private lateinit var barraProgresso: LinearProgressIndicator
    private lateinit var txtSemPendentes: TextView
    private lateinit var txtSemProximas: TextView
    private lateinit var containerProximas: LinearLayout
    private lateinit var adapterPendentes: TarefaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        aplicarMargensDoSistema(findViewById(R.id.raiz))

        txtContador = findViewById(R.id.txtContador)
        barraProgresso = findViewById(R.id.barraProgresso)
        txtSemPendentes = findViewById(R.id.txtSemPendentes)
        txtSemProximas = findViewById(R.id.txtSemProximas)
        containerProximas = findViewById(R.id.containerProximas)

        adapterPendentes = TarefaAdapter(
            mostrarPrioridade = false,
            aoMarcar = { tarefa -> vm.alternarConcluida(tarefa.id) },
            aoAbrir = { tarefa -> abrirTarefa(this, tarefa.id) }
        )
        val lista = findViewById<RecyclerView>(R.id.listaPendentes)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adapterPendentes

        findViewById<FloatingActionButton>(R.id.botaoNovaTarefa).setOnClickListener {
            startActivity(Intent(this, NovaTarefaActivity::class.java))
        }

        configurarBarraInferior(this, R.id.aba_inicio)

        vm.tarefas.observe(this) { tarefas -> mostrar(tarefas) }
    }

    override fun onResume() {
        super.onResume()

        vm.recarregar()
    }

    private fun mostrar(tarefas: List<Tarefa>) {
        val feitas = vm.concluidas(tarefas).size
        txtContador.text = "$feitas / ${tarefas.size}"
        barraProgresso.setProgressCompat(vm.progresso(tarefas), true)

        val pendentes = vm.pendentes(tarefas)
        adapterPendentes.atualizar(pendentes)
        txtSemPendentes.visibility = if (pendentes.isEmpty()) View.VISIBLE else View.GONE

        val proximas = vm.proximas(tarefas)
        containerProximas.removeAllViews()
        for (tarefa in proximas) {
            val linha = LayoutInflater.from(this).inflate(R.layout.item_proxima, containerProximas, false)
            linha.findViewById<TextView>(R.id.txtTitulo).text = tarefa.titulo
            linha.findViewById<TextView>(R.id.txtData).text = tarefa.dataVencimento.take(5)
            linha.setOnClickListener { abrirTarefa(this, tarefa.id) }
            containerProximas.addView(linha)
        }
        txtSemProximas.visibility = if (proximas.isEmpty()) View.VISIBLE else View.GONE
    }
}
