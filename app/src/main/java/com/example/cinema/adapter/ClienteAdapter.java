package com.example.cinema.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.R;
import com.example.cinema.model.Cliente;
import java.util.List;

public class ClienteAdapter extends RecyclerView.Adapter<ClienteAdapter.ViewHolder> {

    public interface OnClienteListener {
        void onExcluir(Cliente cliente);
    }

    private final List<Cliente> clientes;
    private final OnClienteListener listener;

    public ClienteAdapter(List<Cliente> clientes, OnClienteListener listener) {
        this.clientes = clientes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cliente, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Cliente cliente = clientes.get(position);
        holder.txtNome.setText(cliente.getNome());
        holder.txtEmail.setText(cliente.getEmail());
        holder.txtPontos.setText("⭐ " + holder.itemView.getContext()
                .getString(R.string.pontos_placeholder));
        holder.btnExcluir.setOnClickListener(v -> listener.onExcluir(cliente));
    }

    @Override
    public int getItemCount() { return clientes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNome, txtEmail, txtPontos;
        ImageButton btnExcluir;

        ViewHolder(View v) {
            super(v);
            txtNome    = v.findViewById(R.id.txtNomeCliente);
            txtEmail   = v.findViewById(R.id.txtEmailCliente);
            txtPontos  = v.findViewById(R.id.txtPontosCliente);
            btnExcluir = v.findViewById(R.id.btnExcluirCliente);
        }
    }
}