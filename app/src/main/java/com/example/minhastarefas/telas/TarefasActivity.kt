package com.example.minhastarefas.telas

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.minhastarefas.R
import com.example.minhastarefas.viewmodel.TarefasViewModel
import com.google.android.material.divider.MaterialDividerItemDecoration
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class TarefasActivity : AppCompatActivity() {
    private val vm: TarefasViewModel by viewModels()

    private lateinit var adapter: TarefaAdapter
    private lateinit var txtVazio: TextView
    private lateinit var layoutBusca: TextInputLayout
    private lateinit var campoBusca: TextInputEditText
    private lateinit var btnBusca: ImageButton
    private lateinit var botoesFiltro: Map<String, TextView>
    private var filtro = "Todas"
    private var busca = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tarefas)
        aplicarMargensDoSistema(findViewById(R.id.raiz))

        txtVazio = findViewById(R.id.txtVazio)
        layoutBusca = findViewById(R.id.layoutBusca)
        campoBusca = findViewById(R.id.campoBusca)
        btnBusca = findViewById(R.id.btnBusca)

        adapter = TarefaAdapter(
            mostrarPrioridade = true,
            aoMarcar = { tarefa -> vm.alternarConcluida(tarefa.id) },
            aoAbrir = { tarefa -> abrirTarefa(this, tarefa.id) }
        )
        val lista = findViewById<RecyclerView>(R.id.listaTarefas)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adapter

        val divisoria = MaterialDividerItemDecoration(this, LinearLayoutManager.VERTICAL)
        divisoria.dividerColor = getColor(R.color.cinza_claro)
        divisoria.isLastItemDecorated = true
        lista.addItemDecoration(divisoria)

        botoesFiltro = mapOf(
            "Todas" to findViewById(R.id.filtroTodas),
            "Pendentes" to findViewById(R.id.filtroPendentes),
            "Concluídas" to findViewById(R.id.filtroConcluidas)
        )
        botoesFiltro.forEach { (nome, botao) -> botao.setOnClickListener { selecionarFiltro(nome) } }

        selecionarFiltro(savedInstanceState?.getString("filtro") ?: "Todas")

        val teclado = getSystemService(InputMethodManager::class.java)
        btnBusca.setOnClickListener {
            if (layoutBusca.visibility == View.VISIBLE) {
                teclado.hideSoftInputFromWindow(campoBusca.windowToken, 0)
                campoBusca.clearFocus()
                campoBusca.setText("")
                layoutBusca.visibility = View.GONE
                btnBusca.setImageResource(R.drawable.ic_busca)
            } else {
                layoutBusca.visibility = View.VISIBLE
                campoBusca.requestFocus()

                campoBusca.post { teclado.showSoftInput(campoBusca, 0) }
                btnBusca.setImageResource(R.drawable.ic_fechar)
            }
        }
        campoBusca.doAfterTextChanged { texto ->
            busca = texto.toString()
            atualizarLista()
        }

        configurarBarraInferior(this, R.id.aba_tarefas)

        vm.tarefas.observe(this) { atualizarLista() }
    }

    override fun onResume() {
        super.onResume()
        vm.recarregar()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("filtro", filtro)
    }

    private fun selecionarFiltro(nome: String) {
        filtro = nome
        botoesFiltro.forEach { (n, botao) -> botao.isSelected = (n == nome) }
        atualizarLista()
    }

    private fun atualizarLista() {
        val tarefas = vm.tarefas.value ?: return
        val filtrada = when (filtro) {
            "Pendentes" -> vm.pendentes(tarefas)
            "Concluídas" -> vm.concluidas(tarefas)
            else -> tarefas
        }.filter { it.titulo.contains(busca.trim(), ignoreCase = true) }

        adapter.atualizar(filtrada)
        txtVazio.visibility = if (filtrada.isEmpty()) View.VISIBLE else View.GONE
    }
}
