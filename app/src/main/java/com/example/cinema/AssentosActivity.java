package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.cinema.database.ClienteDAO;
import com.example.cinema.database.IngressoDAO;
import com.example.cinema.database.SessaoDAO;
import com.example.cinema.model.CartaoFidelidade;
import com.example.cinema.model.Cliente;
import com.example.cinema.model.Ingresso;
import com.example.cinema.model.Sessao;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AssentosActivity extends AppCompatActivity {

    // fileiras e qtd de assentos por fileira
    private static final String[] FILEIRAS = {"A","B","C","D","E","F","G","H"};
    private static final int[]    COLUNAS  = { 6,  8, 10, 10, 10, 10,  8,  6};

    private String assentoSelecionado = null;
    private Button btnAnterior = null;

    private Sessao sessao;
    private List<Cliente> clientes;

    private TextView txtAssentoSelecionado;
    private TextView txtValorAssento;
    private CardView cardResumo;
    private Spinner  spinnerTipo;

    // assentos já ocupados (vindos do banco)
    private List<String> ocupados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assentos);
        setTitle("Escolha o Assento");

        int sessaoId = getIntent().getIntExtra("sessao_id", -1);

        SessaoDAO dao = new SessaoDAO(this);
        List<Sessao> todas = dao.listarTodas();
        for (Sessao s : todas) {
            if (s.getId() == sessaoId) { sessao = s; break; }
        }

        if (sessao == null) { finish(); return; }

        clientes = new ClienteDAO(this).listarTodos();

        // assentos simulados como ocupados para demonstração
        ocupados = Arrays.asList(
                "A2","A5","B3","B7","C1","C5","C9",
                "D4","D6","E2","E8","F3","F7","G2","G6"
        );

        txtAssentoSelecionado = findViewById(R.id.txtAssentoSelecionado);
        txtValorAssento       = findViewById(R.id.txtValorAssento);
        cardResumo            = findViewById(R.id.cardResumo);
        spinnerTipo           = findViewById(R.id.spinnerTipoAssento);

        TextView txtInfo  = findViewById(R.id.txtInfoSessao);
        TextView txtPreco = findViewById(R.id.txtPrecoSessaoAssentos);
        txtInfo.setText(sessao.getNomeFilme() + "  ·  " + sessao.getData() + " às " + sessao.getHorario());
        txtPreco.setText("Preço base: R$ " + String.format("%.2f", sessao.getPrecoBase()));

        spinnerTipo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { atualizarValor(); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        construirMapa();

        findViewById(R.id.btnConfirmarAssento).setOnClickListener(v -> confirmarCompra());
    }

    private void construirMapa() {
        LinearLayout layoutMapa = findViewById(R.id.layoutMapa);
        layoutMapa.removeAllViews();

        for (int fi = 0; fi < FILEIRAS.length; fi++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.setMargins(0, 0, 0, 8);
            row.setLayoutParams(rowParams);

            // label da fileira (esquerda)
            TextView label = new TextView(this);
            label.setText(FILEIRAS[fi]);
            label.setTextSize(13);
            label.setTextColor(0xFF888888);
            label.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams lblParams = new LinearLayout.LayoutParams(36, LinearLayout.LayoutParams.WRAP_CONTENT);
            label.setLayoutParams(lblParams);
            label.setGravity(android.view.Gravity.CENTER);
            row.addView(label);

            // assentos
            for (int col = 1; col <= COLUNAS[fi]; col++) {
                String id = FILEIRAS[fi] + col;
                Button btn = new Button(this);
                btn.setText(String.valueOf(col));
                btn.setTextSize(10);
                btn.setPadding(0, 0, 0, 0);

                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                        dpToPx(34), dpToPx(30));
                btnParams.setMargins(3, 0, 3, 0);
                btn.setLayoutParams(btnParams);

                if (ocupados.contains(id)) {
                    btn.setBackgroundResource(R.drawable.bg_assento_ocupado);
                    btn.setTextColor(0xFFBDBDBD);
                    btn.setEnabled(false);
                } else {
                    btn.setBackgroundResource(R.drawable.bg_assento_livre);
                    btn.setTextColor(0xFF2E7D32);
                    btn.setTag(id);
                    btn.setOnClickListener(v -> selecionarAssento((String) v.getTag(), (Button) v));
                }

                row.addView(btn);
            }

            // label da fileira (direita)
            TextView labelDir = new TextView(this);
            labelDir.setText(FILEIRAS[fi]);
            labelDir.setTextSize(13);
            labelDir.setTextColor(0xFF888888);
            labelDir.setTypeface(null, android.graphics.Typeface.BOLD);
            labelDir.setLayoutParams(lblParams);
            labelDir.setGravity(android.view.Gravity.CENTER);
            row.addView(labelDir);

            layoutMapa.addView(row);
        }
    }

    private void selecionarAssento(String id, Button btn) {
        // deseleciona anterior
        if (btnAnterior != null) {
            btnAnterior.setBackgroundResource(R.drawable.bg_assento_livre);
            btnAnterior.setTextColor(0xFF2E7D32);
        }

        if (id.equals(assentoSelecionado)) {
            // toque no mesmo = deseleciona
            assentoSelecionado = null;
            btnAnterior = null;
            cardResumo.setVisibility(View.GONE);
            return;
        }

        btn.setBackgroundResource(R.drawable.bg_assento_selecionado);
        btn.setTextColor(0xFFFFFFFF);
        assentoSelecionado = id;
        btnAnterior = btn;

        txtAssentoSelecionado.setText("Fileira " + id.charAt(0) + "  Nº " + id.substring(1));
        atualizarValor();
        cardResumo.setVisibility(View.VISIBLE);
    }

    private void atualizarValor() {
        if (sessao == null) return;
        String tipo = spinnerTipo.getSelectedItem() != null
                ? spinnerTipo.getSelectedItem().toString() : "Inteira";
        double valor = tipo.equals("Meia-entrada")
                ? sessao.getPrecoBase() / 2 : sessao.getPrecoBase();
        txtValorAssento.setText(String.format("R$ %.2f", valor));
    }

    private void confirmarCompra() {
        if (assentoSelecionado == null) {
            Toast.makeText(this, "Selecione um assento!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (clientes.isEmpty()) {
            Toast.makeText(this, "Nenhum cliente cadastrado!", Toast.LENGTH_SHORT).show();
            return;
        }

        // usa o primeiro cliente por padrão (pode evoluir para spinner)
        Cliente cliente = clientes.get(0);
        String tipo = spinnerTipo.getSelectedItem().toString();
        double valor = tipo.equals("Meia-entrada")
                ? sessao.getPrecoBase() / 2 : sessao.getPrecoBase();

        Ingresso ingresso = new Ingresso(
                sessao.getId(), cliente.getId(),
                assentoSelecionado, valor, tipo);
        new IngressoDAO(this).inserir(ingresso);

        // pontua cartão fidelidade
        ClienteDAO clienteDAO = new ClienteDAO(this);
        CartaoFidelidade cartao = clienteDAO.buscarCartaoPorCliente(cliente.getId());
        if (cartao != null) {
            cartao.adicionarPontos(10);
            clienteDAO.atualizarPontos(cliente.getId(), cartao.getPontos());
        }

        Toast.makeText(this,
                "Ingresso comprado! Assento " + assentoSelecionado +
                        " — R$ " + String.format("%.2f", valor),
                Toast.LENGTH_LONG).show();
        finish();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}