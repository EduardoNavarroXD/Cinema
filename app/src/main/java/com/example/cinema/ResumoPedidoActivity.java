package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cinema.database.SessaoDAO;
import com.example.cinema.model.Sessao;
import java.util.ArrayList;
import java.util.List;

public class ResumoPedidoActivity extends AppCompatActivity {

    private Sessao sessao;
    private ArrayList<String> assentos;
    private double total = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumo_pedido);
        setTitle("Resumo do pedido");

        int sessaoId = getIntent().getIntExtra("sessao_id", -1);
        assentos = getIntent().getStringArrayListExtra("assentos");

        for (Sessao s : new SessaoDAO(this).listarTodas()) {
            if (s.getId() == sessaoId) { sessao = s; break; }
        }
        if (sessao == null || assentos == null) { finish(); return; }

        ((TextView) findViewById(R.id.txtFilmeResumo)).setText(sessao.getNomeFilme());
        ((TextView) findViewById(R.id.txtSessaoResumo)).setText(
                sessao.getData() + "  ·  " + sessao.getHorario());

        LinearLayout layoutItens = findViewById(R.id.layoutItensResumo);
        final List<String> tipos = new ArrayList<>();

        for (String assento : assentos) {
            tipos.add("Inteira");

            View item = LayoutInflater.from(this)
                    .inflate(R.layout.item_resumo_ingresso, layoutItens, false);

            TextView txtAssento = item.findViewById(R.id.txtAssentoItem);
            TextView txtValorItem = item.findViewById(R.id.txtValorItem);
            Spinner spinnerTipo = item.findViewById(R.id.spinnerTipoItem);

            txtAssento.setText("Assento " + assento);

            int index = tipos.size() - 1;
            double valorInicial = sessao.getPrecoBase();
            total += valorInicial;
            txtValorItem.setText(String.format("R$ %.2f", valorInicial));

            spinnerTipo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                    String tipo = pos == 0 ? "Inteira" : "Meia-entrada";
                    tipos.set(index, tipo);
                    double novoValor = tipo.equals("Meia-entrada")
                            ? sessao.getPrecoBase() / 2 : sessao.getPrecoBase();
                    txtValorItem.setText(String.format("R$ %.2f", novoValor));
                    recalcularTotal(layoutItens);
                }
                @Override public void onNothingSelected(AdapterView<?> p) {}
            });

            layoutItens.addView(item);
        }

        atualizarTotal();

        findViewById(R.id.btnEscolherPagamento).setOnClickListener(v -> {
            double totalFinal = calcularTotal(layoutItens);
            Intent intent = new Intent(this, PagamentoActivity.class);
            intent.putExtra("sessao_id", sessao.getId());
            intent.putStringArrayListExtra("assentos", assentos);
            intent.putExtra("total", totalFinal);
            startActivity(intent);
        });
    }

    private double calcularTotal(LinearLayout layout) {
        double t = 0;
        for (int i = 0; i < layout.getChildCount(); i++) {
            View item = layout.getChildAt(i);
            Spinner sp = item.findViewById(R.id.spinnerTipoItem);
            if (sp != null) {
                String tipo = sp.getSelectedItem().toString();
                t += tipo.equals("Meia-entrada")
                        ? sessao.getPrecoBase() / 2 : sessao.getPrecoBase();
            }
        }
        return t;
    }

    private void recalcularTotal(LinearLayout layout) {
        total = calcularTotal(layout);
        atualizarTotal();
    }

    private void atualizarTotal() {
        ((TextView) findViewById(R.id.txtTotalResumo))
                .setText(String.format("R$ %.2f", total));
        int pontos = assentos.size() * 10;
        ((TextView) findViewById(R.id.txtPontosGanhar))
                .setText("Voce vai ganhar +" + pontos + " pontos fidelidade");
    }
}