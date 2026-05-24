package com.example.cinema;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.adapter.SessaoAdapter;
import com.example.cinema.database.FilmeDAO;
import com.example.cinema.database.SessaoDAO;
import com.example.cinema.model.Filme;
import com.example.cinema.model.Sessao;
import java.util.List;

public class SessoesActivity extends AppCompatActivity {

    private SessaoDAO dao;
    private SessaoAdapter adapter;
    private List<Sessao> sessoes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sessoes);
        setTitle("Sessões");

        dao = new SessaoDAO(this);
        sessoes = dao.listarTodas();

        RecyclerView recycler = findViewById(R.id.recyclerSessoes);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SessaoAdapter(sessoes, new SessaoAdapter.OnSessaoListener() {
            @Override
            public void onExcluir(Sessao sessao) {
                new AlertDialog.Builder(SessoesActivity.this)
                        .setTitle("Remover Sessão")
                        .setMessage("Deseja remover esta sessão?")
                        .setPositiveButton("Remover", (d, w) -> {
                            dao.excluir(sessao.getId());
                            sessoes.remove(sessao);
                            adapter.notifyDataSetChanged();
                            Toast.makeText(SessoesActivity.this,
                                    "Sessão removida!", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }

            @Override
            public void onComprar(Sessao sessao) {
                Intent intent = new Intent(SessoesActivity.this, AssentosActivity.class);
                intent.putExtra("sessao_id", sessao.getId());
                startActivity(intent);
            }
        });

        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddSessao).setOnClickListener(v -> mostrarDialogAddSessao());
    }

    private void mostrarDialogAddSessao() {
        FilmeDAO filmeDAO = new FilmeDAO(this);
        List<Filme> filmes = filmeDAO.listarTodos();

        if (filmes.isEmpty()) {
            Toast.makeText(this, "Cadastre filmes primeiro!", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 20, 60, 20);

        Spinner spinnerFilme = new Spinner(this);
        ArrayAdapter<Filme> filmeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, filmes);
        spinnerFilme.setAdapter(filmeAdapter);
        layout.addView(spinnerFilme);

        EditText etData = new EditText(this);
        etData.setHint("Data (dd/MM/yyyy)");
        layout.addView(etData);

        EditText etHorario = new EditText(this);
        etHorario.setHint("Horário (HH:mm)");
        layout.addView(etHorario);

        EditText etPreco = new EditText(this);
        etPreco.setHint("Preço base (ex: 25.00)");
        etPreco.setInputType(android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL |
                android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etPreco);

        new AlertDialog.Builder(this)
                .setTitle("Nova Sessão")
                .setView(layout)
                .setPositiveButton("Salvar", (d, w) -> {
                    String data     = etData.getText().toString().trim();
                    String horario  = etHorario.getText().toString().trim();
                    String precoStr = etPreco.getText().toString().trim();

                    if (data.isEmpty() || horario.isEmpty() || precoStr.isEmpty()) {
                        Toast.makeText(this, "Preencha todos os campos!",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Filme filmeSelecionado = (Filme) spinnerFilme.getSelectedItem();
                    Sessao sessao = new Sessao(
                            filmeSelecionado.getId(), 1,
                            horario, data,
                            Double.parseDouble(precoStr));
                    sessao.setNomeFilme(filmeSelecionado.getTitulo());

                    long id = dao.inserir(sessao);
                    sessao.setId((int) id);
                    sessoes.add(sessao);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Sessão adicionada!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}