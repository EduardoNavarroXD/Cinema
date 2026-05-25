package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ConfirmacaoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmacao);

        String filme      = getIntent().getStringExtra("filme");
        String data       = getIntent().getStringExtra("data");
        String hora       = getIntent().getStringExtra("hora");
        double total      = getIntent().getDoubleExtra("total", 0);
        String metodo     = getIntent().getStringExtra("metodo");
        int pontos        = getIntent().getIntExtra("pontos", 0);
        boolean bilheteria = getIntent().getBooleanExtra("bilheteria", false);
        ArrayList<String> assentos = getIntent().getStringArrayListExtra("assentos");

        TextView txtTitulo    = findViewById(R.id.txtTituloConfirmacao);
        TextView txtSubtitulo = findViewById(R.id.txtSubtituloConfirmacao);
        TextView txtIcone     = findViewById(R.id.txtIconeConfirmacao);
        TextView txtPontos    = findViewById(R.id.txtPontosConfirmacao);
        View cardPontos       = findViewById(R.id.cardPontosConfirmacao);

        if (bilheteria) {
            // modo bilheteria
            setTitle("Pedido gerado");
            txtIcone.setText("🎟");
            txtTitulo.setText("Pedido gerado!");
            txtSubtitulo.setText("Va ate a bilheteria para efetuar o pagamento e retirar seus ingressos. Leve este codigo:");

            // mostra codigo do pedido
            TextView txtCodigo = findViewById(R.id.txtCodigoPedido);
            View cardCodigo    = findViewById(R.id.cardCodigoPedido);
            cardCodigo.setVisibility(View.VISIBLE);
            txtCodigo.setText(gerarCodigo(assentos));

            // esconde pontos pois ainda nao pagou
            cardPontos.setVisibility(View.GONE);

        } else {
            // modo pagamento confirmado
            setTitle("Compra confirmada");
            txtIcone.setText("✓");
            txtTitulo.setText("Compra confirmada!");
            txtSubtitulo.setText("Pago via " + metodo);
            txtPontos.setText("+" + pontos + " pontos adicionados ao seu cartao!");
            cardPontos.setVisibility(View.VISIBLE);
            findViewById(R.id.cardCodigoPedido).setVisibility(View.GONE);
        }

        ((TextView) findViewById(R.id.txtFilmeConfirmacao)).setText(filme);
        ((TextView) findViewById(R.id.txtSessaoConfirmacao)).setText(data + "  ·  " + hora);
        ((TextView) findViewById(R.id.txtAssentosConfirmacao))
                .setText("Assentos: " + String.join(", ", assentos));
        ((TextView) findViewById(R.id.txtTotalConfirmacao))
                .setText(String.format("R$ %.2f", total));

        findViewById(R.id.btnVerIngressos).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
            finish();
        });
    }

    private String gerarCodigo(ArrayList<String> assentos) {
        // gera codigo legivel baseado nos assentos e timestamp
        long ts = System.currentTimeMillis() % 100000;
        String base = assentos.isEmpty() ? "X" : assentos.get(0);
        return "CIN-" + base.toUpperCase() + "-" + ts;
    }
}