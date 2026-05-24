package com.example.cinema.adapter;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.R;
import com.example.cinema.database.DatabaseHelper;
import com.example.cinema.model.Ingresso;
import java.util.List;

public class MeuIngressoAdapter extends RecyclerView.Adapter<MeuIngressoAdapter.ViewHolder> {

    private final List<Ingresso> ingressos;
    private final Context context;

    public MeuIngressoAdapter(List<Ingresso> ingressos, Context context) {
        this.ingressos = ingressos;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meu_ingresso, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ingresso ingresso = ingressos.get(position);

        // busca nome do filme e horario via join
        String nomeFilme = "Filme";
        String dataHora  = "";
        try {
            SQLiteDatabase db = new DatabaseHelper(context).getReadableDatabase();
            Cursor c = db.rawQuery(
                    "SELECT f.titulo, s.horario, s.data FROM ingressos i " +
                            "JOIN sessoes s ON i.sessao_id = s.id " +
                            "JOIN filmes f ON s.filme_id = f.id " +
                            "WHERE i.id = ?",
                    new String[]{String.valueOf(ingresso.getId())});
            if (c.moveToFirst()) {
                nomeFilme = c.getString(0);
                dataHora  = c.getString(2) + " às " + c.getString(1);
            }
            c.close();
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        holder.txtFilme.setText(nomeFilme);
        holder.txtAssento.setText(dataHora + "  ·  Assento " + ingresso.getAssento()
                + "  ·  " + ingresso.getTipo());
        holder.txtValor.setText(String.format("R$ %.2f", ingresso.getValor()));
    }

    @Override
    public int getItemCount() { return ingressos.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtFilme, txtAssento, txtValor;

        ViewHolder(View v) {
            super(v);
            txtFilme   = v.findViewById(R.id.txtFilmeIngresso);
            txtAssento = v.findViewById(R.id.txtAssentoIngresso);
            txtValor   = v.findViewById(R.id.txtValorIngresso);
        }
    }
}