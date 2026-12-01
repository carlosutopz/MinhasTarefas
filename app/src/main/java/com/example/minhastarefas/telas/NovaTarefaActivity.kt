package com.example.minhastarefas.telas

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.minhastarefas.R
import com.example.minhastarefas.model.CATEGORIAS
import com.example.minhastarefas.model.Prioridade
import com.example.minhastarefas.model.Tarefa
import com.example.minhastarefas.viewmodel.TarefasViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NovaTarefaActivity : AppCompatActivity() {
    private val vm: TarefasViewModel by viewModels()

    private var tarefaExistente: Tarefa? = null
    private var prioridade: Prioridade? = null

    private lateinit var layoutTitulo: TextInputLayout
    private lateinit var campoTitulo: TextInputEditText
    private lateinit var campoDescricao: TextInputEditText
    private lateinit var layoutData: TextInputLayout
    private lateinit var campoData: TextInputEditText
    private lateinit var layoutCategoria: TextInputLayout
    private lateinit var campoCategoria: MaterialAutoCompleteTextView
    private lateinit var txtErroPrioridade: TextView
    private lateinit var botoesPrioridade: Map<Prioridade, TextView>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nova_tarefa)
        aplicarMargensDoSistema(findViewById(R.id.raiz), incluirTeclado = true)

        layoutTitulo = findViewById(R.id.layoutTitulo)
        campoTitulo = findViewById(R.id.campoTitulo)
        campoDescricao = findViewById(R.id.campoDescricao)
        layoutData = findViewById(R.id.layoutData)
        campoData = findViewById(R.id.campoData)
        layoutCategoria = findViewById(R.id.layoutCategoria)
        campoCategoria = findViewById(R.id.campoCategoria)
        txtErroPrioridade = findViewById(R.id.txtErroPrioridade)
        botoesPrioridade = mapOf(
            Prioridade.ALTA to findViewById(R.id.prioAlta),
            Prioridade.MEDIA to findViewById(R.id.prioMedia),
            Prioridade.BAIXA to findViewById(R.id.prioBaixa)
        )

        val id = intent.getLongExtra(EXTRA_ID_TAREFA, -1L)
        if (id != -1L) tarefaExistente = vm.buscarPorId(id)

        campoCategoria.setSimpleItems(CATEGORIAS.toTypedArray())

        findViewById<ImageButton>(R.id.btnVoltar).setOnClickListener { finish() }
        campoData.setOnClickListener { abrirCalendario() }
        botoesPrioridade.forEach { (p, botao) -> botao.setOnClickListener { selecionarPrioridade(p) } }
        findViewById<MaterialButton>(R.id.btnSalvar).setOnClickListener { salvar() }

        campoTitulo.doAfterTextChanged { mostrarErro(layoutTitulo, null) }
        campoCategoria.doAfterTextChanged { mostrarErro(layoutCategoria, null) }

        tarefaExistente?.let { tarefa ->
            findViewById<TextView>(R.id.txtTituloTela).text = "Editar tarefa"
            val btnExcluir = findViewById<MaterialButton>(R.id.btnExcluir)
            btnExcluir.visibility = View.VISIBLE
            btnExcluir.setOnClickListener { confirmarExclusao(tarefa) }

            if (savedInstanceState == null) {
                campoTitulo.setText(tarefa.titulo)
                campoDescricao.setText(tarefa.descricao)
                campoData.setText(tarefa.dataVencimento)
                campoCategoria.setText(tarefa.categoria, false)
                selecionarPrioridade(tarefa.prioridade)
            }
        }

        savedInstanceState?.getString("prioridade")?.let { selecionarPrioridade(Prioridade.valueOf(it)) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("prioridade", prioridade?.name)
    }

    private fun selecionarPrioridade(p: Prioridade) {
        prioridade = p
        botoesPrioridade.forEach { (chave, botao) -> botao.isSelected = (chave == p) }
        txtErroPrioridade.visibility = View.GONE
    }

    private fun abrirCalendario() {
        val calendario = Calendar.getInstance()

        try {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .parse(campoData.text.toString())?.let { calendario.time = it }
        } catch (e: Exception) {  }

        DatePickerDialog(
            this,
            { _, ano, mes, dia ->
                campoData.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", dia, mes + 1, ano))
                mostrarErro(layoutData, null)
            },
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun salvar() {
        val titulo = campoTitulo.text.toString()
        val descricao = campoDescricao.text.toString()
        val data = campoData.text.toString()
        val categoria = campoCategoria.text.toString()

        val erros = vm.validar(titulo, data, categoria, prioridade)
        mostrarErro(layoutTitulo, erros["titulo"])
        mostrarErro(layoutData, erros["data"])
        mostrarErro(layoutCategoria, erros["categoria"])
        txtErroPrioridade.visibility = if ("prioridade" in erros) View.VISIBLE else View.GONE
        if (erros.isNotEmpty()) return

        val existente = tarefaExistente
        if (existente != null) {
            vm.editar(
                existente.copy(
                    titulo = titulo.trim(), descricao = descricao.trim(),
                    dataVencimento = data, categoria = categoria, prioridade = prioridade!!
                )
            )
            Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show()
        } else {
            vm.adicionar(titulo, descricao, data, categoria, prioridade!!)
            Toast.makeText(this, "Tarefa criada!", Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    private fun mostrarErro(layout: TextInputLayout, mensagem: String?) {
        layout.error = mensagem
        layout.isErrorEnabled = mensagem != null
    }

    private fun confirmarExclusao(tarefa: Tarefa) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Excluir tarefa?")
            .setMessage("\"${tarefa.titulo}\" será apagada.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Excluir") { _, _ ->
                vm.excluir(tarefa.id)
                Toast.makeText(this, "Tarefa excluída", Toast.LENGTH_SHORT).show()
                finish()
            }
            .show()
    }
}
