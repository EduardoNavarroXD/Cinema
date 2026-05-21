package com.example.cinema;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.adapter.FilmeAdapter;
import com.example.cinema.database.FilmeDAO;
import com.example.cinema.model.Filme;
import java.util.List;

public class FilmesActivity extends AppCompatActivity {

    private FilmeDAO dao;
    private FilmeAdapter adapter;
    private List<Filme> filmes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filmes);
        setTitle("Filmes em Cartaz");

        dao = new FilmeDAO(this);
        filmes = dao.listarTodos();

        RecyclerView recycler = findViewById(R.id.recyclerFilmes);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FilmeAdapter(filmes, filme -> {
            new AlertDialog.Builder(this)
                    .setTitle("Remover Filme")
                    .setMessage("Deseja remover \"" + filme.getTitulo() + "\"?")
                    .setPositiveButton("Remover", (d, w) -> {
                        dao.excluir(filme.getId());
                        filmes.remove(filme);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, "Filme removido!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddFilme).setOnClickListener(v -> mostrarDialogAddFilme());
    }

    private void mostrarDialogAddFilme() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 20, 60, 20);

        EditText etTitulo = new EditText(this);
        etTitulo.setHint("Título do filme");
        layout.addView(etTitulo);

        EditText etGenero = new EditText(this);
        etGenero.setHint("Gênero (ex: Ação, Drama)");
        layout.addView(etGenero);

        EditText etDuracao = new EditText(this);
        etDuracao.setHint("Duração em minutos");
        etDuracao.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etDuracao);

        new AlertDialog.Builder(this)
                .setTitle("Novo Filme")
                .setView(layout)
                .setPositiveButton("Salvar", (d, w) -> {
                    String titulo = etTitulo.getText().toString().trim();
                    String genero = etGenero.getText().toString().trim();
                    String duracaoStr = etDuracao.getText().toString().trim();

                    if (titulo.isEmpty() || genero.isEmpty() || duracaoStr.isEmpty()) {
                        Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Filme filme = new Filme(titulo, genero, Integer.parseInt(duracaoStr));
                    long id = dao.inserir(filme);
                    filme.setId((int) id);
                    filmes.add(filme);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Filme adicionado!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}