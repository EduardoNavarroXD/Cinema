package com.example.cinema.adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.AssentosActivity;
import com.example.cinema.R;
import com.example.cinema.model.Filme;
import com.example.cinema.model.Sessao;
import java.util.ArrayList;
import java.util.List;

public class FilmeSessionAdapter extends RecyclerView.Adapter<FilmeSessionAdapter.ViewHolder> {

    private final List<Filme> filmes;
    private final List<Sessao> sessoes;
    private final Activity activity;

    public FilmeSessionAdapter(List<Filme> filmes, List<Sessao> sessoes, Activity activity) {
        this.filmes = filmes;
        this.sessoes = sessoes;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_filme_home, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Filme filme = filmes.get(position);

        holder.txtTitulo.setText(filme.getTitulo());

        int h = filme.getDuracaoMinutos() / 60;
        int m = filme.getDuracaoMinutos() % 60;
        holder.txtInfo.setText(h + "h " + m + "min");
        holder.txtGenero.setText(filme.getGenero());

        // filtra sessoes desse filme
        List<Sessao> sessoesDoFilme = new ArrayList<>();
        for (Sessao s : sessoes) {
            if (s.getFilmeId() == filme.getId()) {
                sessoesDoFilme.add(s);
            }
        }

        // limpa horarios anteriores
        holder.layoutHorarios.removeAllViews();

        if (sessoesDoFilme.isEmpty()) {
            TextView txtSem = new TextView(activity);
            txtSem.setText("Sem sessoes hoje");
            txtSem.setTextSize(12);
            txtSem.setTextColor(0xFF888888);
            holder.layoutHorarios.addView(txtSem);
            return;
        }

        // cria um botao para cada horario
        for (Sessao sessao : sessoesDoFilme) {
            Button btnHorario = new Button(activity);
            btnHorario.setText(sessao.getHorario());
            btnHorario.setTextSize(12);
            btnHorario.setTextColor(0xFFE63946);
            btnHorario.setBackgroundResource(R.drawable.bg_horario);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 8, 0);
            btnHorario.setLayoutParams(params);

            btnHorario.setOnClickListener(v -> {
                Intent intent = new Intent(activity, AssentosActivity.class);
                intent.putExtra("sessao_id", sessao.getId());
                activity.startActivity(intent);
            });

            holder.layoutHorarios.addView(btnHorario);
        }
    }

    @Override
    public int getItemCount() { return filmes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtInfo, txtGenero;
        LinearLayout layoutHorarios;

        ViewHolder(View v) {
            super(v);
            txtTitulo      = v.findViewById(R.id.txtTituloHome);
            txtInfo        = v.findViewById(R.id.txtInfoHome);
            txtGenero      = v.findViewById(R.id.txtGeneroTag);
            layoutHorarios = v.findViewById(R.id.layoutHorarios);
        }
    }
}