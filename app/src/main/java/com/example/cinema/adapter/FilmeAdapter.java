package com.example.cinema.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.R;
import com.example.cinema.model.Filme;
import java.util.List;

public class FilmeAdapter extends RecyclerView.Adapter<FilmeAdapter.ViewHolder> {

    public interface OnFilmeListener {
        void onExcluir(Filme filme);
    }

    private final List<Filme> filmes;
    private final OnFilmeListener listener;

    public FilmeAdapter(List<Filme> filmes, OnFilmeListener listener) {
        this.filmes = filmes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_filme, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Filme filme = filmes.get(position);
        holder.txtTitulo.setText(filme.getTitulo());

        // formata duração como "2h 47min"
        int h = filme.getDuracaoMinutos() / 60;
        int m = filme.getDuracaoMinutos() % 60;
        String duracao = h + "h " + m + "min";
        holder.txtGenero.setText(filme.getGenero() + "  ·  " + duracao);

        holder.btnExcluir.setOnClickListener(v -> listener.onExcluir(filme));
    }

    @Override
    public int getItemCount() { return filmes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtGenero;
        ImageButton btnExcluir;

        ViewHolder(View v) {
            super(v);
            txtTitulo = v.findViewById(R.id.txtTituloFilme);
            txtGenero = v.findViewById(R.id.txtGeneroFilme);
            btnExcluir = v.findViewById(R.id.btnExcluirFilme);
        }
    }
}