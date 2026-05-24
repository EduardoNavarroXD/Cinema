package com.example.cinema.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.R;
import com.example.cinema.model.Sessao;
import java.util.List;

public class SessaoAdapter extends RecyclerView.Adapter<SessaoAdapter.ViewHolder> {

    public interface OnSessaoListener {
        void onExcluir(Sessao sessao);
        void onComprar(Sessao sessao);
    }

    private final List<Sessao> sessoes;
    private final OnSessaoListener listener;

    public SessaoAdapter(List<Sessao> sessoes, OnSessaoListener listener) {
        this.sessoes = sessoes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sessao, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Sessao sessao = sessoes.get(position);
        holder.txtNomeFilme.setText(sessao.getNomeFilme());
        holder.txtDataHora.setText(sessao.getData() + " às " + sessao.getHorario());
        holder.txtPreco.setText(String.format("R$ %.2f", sessao.getPrecoBase()));
        holder.btnExcluir.setOnClickListener(v -> listener.onExcluir(sessao));
        holder.itemView.setOnClickListener(v -> listener.onComprar(sessao));
    }

    @Override
    public int getItemCount() { return sessoes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNomeFilme, txtDataHora, txtPreco;
        ImageButton btnExcluir;

        ViewHolder(View v) {
            super(v);
            txtNomeFilme = v.findViewById(R.id.txtNomeFilmeSessao);
            txtDataHora  = v.findViewById(R.id.txtDataHoraSessao);
            txtPreco     = v.findViewById(R.id.txtPrecoSessao);
            btnExcluir   = v.findViewById(R.id.btnExcluirSessao);
        }
    }
}