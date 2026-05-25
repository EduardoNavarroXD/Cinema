package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.cinema.database.SessaoDAO;
import com.example.cinema.model.Sessao;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AssentosActivity extends AppCompatActivity {

    private static final String[] FILEIRAS = {"A","B","C","D","E","F","G","H"};
    private static final int[]    COLUNAS  = { 6,  8, 10, 10, 10, 10,  8,  6};

    private final List<String> selecionados = new ArrayList<>();
    private final List<Button> botoesSelecionados = new ArrayList<>();

    private Sessao sessao;

    private TextView txtAssentosSelecionados;
    private TextView txtTotalAssentos;
    private TextView txtPrecoBase;
    private CardView cardResumo;

    private final List<String> ocupados = Arrays.asList(
            "A2","A5","B3","B7","C1","C5","C9",
            "D4","D6","E2","E8","F3","F7","G2","G6");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assentos);
        setTitle("Escolha os assentos");

        int sessaoId = getIntent().getIntExtra("sessao_id", -1);
        for (Sessao s : new SessaoDAO(this).listarTodas()) {
            if (s.getId() == sessaoId) { sessao = s; break; }
        }
        if (sessao == null) { finish(); return; }

        ((TextView) findViewById(R.id.txtTituloSessao)).setText(sessao.getNomeFilme());
        ((TextView) findViewById(R.id.txtInfoSessao)).setText(
                sessao.getData() + "  ·  " + sessao.getHorario() +
                        "  ·  R$ " + String.format("%.2f", sessao.getPrecoBase()) + " por assento");

        txtAssentosSelecionados = findViewById(R.id.txtAssentosSelecionados);
        txtTotalAssentos        = findViewById(R.id.txtTotalAssentos);
        txtPrecoBase            = findViewById(R.id.txtPrecoBase);
        cardResumo              = findViewById(R.id.cardResumo);

        construirMapa();

        findViewById(R.id.btnContinuar).setOnClickListener(v -> irParaResumo());
    }

    private void construirMapa() {
        LinearLayout layoutMapa = findViewById(R.id.layoutMapa);
        layoutMapa.removeAllViews();

        for (int fi = 0; fi < FILEIRAS.length; fi++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rp.setMargins(0, 0, 0, 8);
            row.setLayoutParams(rp);

            TextView lbl = criarLabel(FILEIRAS[fi]);
            row.addView(lbl);

            for (int col = 1; col <= COLUNAS[fi]; col++) {
                String id = FILEIRAS[fi] + col;
                Button btn = new Button(this);
                btn.setText(String.valueOf(col));
                btn.setTextSize(10);
                btn.setPadding(0, 0, 0, 0);
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(36), dp(30));
                bp.setMargins(3, 0, 3, 0);
                btn.setLayoutParams(bp);

                if (ocupados.contains(id)) {
                    btn.setBackgroundResource(R.drawable.bg_assento_ocupado);
                    btn.setTextColor(0xFFBDBDBD);
                    btn.setEnabled(false);
                } else {
                    btn.setBackgroundResource(R.drawable.bg_assento_livre);
                    btn.setTextColor(0xFF2E7D32);
                    btn.setTag(id);
                    btn.setOnClickListener(v -> toggleAssento((String) v.getTag(), (Button) v));
                }
                row.addView(btn);
            }

            row.addView(criarLabel(FILEIRAS[fi]));
            layoutMapa.addView(row);
        }
    }

    private void toggleAssento(String id, Button btn) {
        if (selecionados.contains(id)) {
            selecionados.remove(id);
            botoesSelecionados.remove(btn);
            btn.setBackgroundResource(R.drawable.bg_assento_livre);
            btn.setTextColor(0xFF2E7D32);
        } else {
            selecionados.add(id);
            botoesSelecionados.add(btn);
            btn.setBackgroundResource(R.drawable.bg_assento_selecionado);
            btn.setTextColor(0xFFFFFFFF);
        }
        atualizarResumo();
    }

    private void atualizarResumo() {
        if (selecionados.isEmpty()) {
            cardResumo.setVisibility(View.GONE);
            return;
        }
        cardResumo.setVisibility(View.VISIBLE);
        String lista = String.join("  ·  ", selecionados);
        int qtd = selecionados.size();
        double total = qtd * sessao.getPrecoBase();

        txtAssentosSelecionados.setText(qtd + " assento(s): " + lista);
        txtTotalAssentos.setText(String.format("R$ %.2f", total));
        txtPrecoBase.setText("R$ " + String.format("%.2f", sessao.getPrecoBase()) +
                " × " + qtd + " ingresso(s)");
    }

    private void irParaResumo() {
        if (selecionados.isEmpty()) {
            Toast.makeText(this, "Selecione pelo menos um assento!", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, ResumoPedidoActivity.class);
        intent.putExtra("sessao_id", sessao.getId());
        intent.putStringArrayListExtra("assentos", new ArrayList<>(selecionados));
        startActivity(intent);
    }

    private TextView criarLabel(String texto) {
        TextView lbl = new TextView(this);
        lbl.setText(texto);
        lbl.setTextSize(12);
        lbl.setTextColor(0xFF888888);
        lbl.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(28),
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lbl.setLayoutParams(p);
        lbl.setGravity(android.view.Gravity.CENTER);
        return lbl;
    }

    private int dp(int val) {
        return Math.round(val * getResources().getDisplayMetrics().density);
    }
}