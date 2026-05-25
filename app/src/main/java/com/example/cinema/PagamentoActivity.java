package com.example.cinema;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cinema.database.ClienteDAO;
import com.example.cinema.database.IngressoDAO;
import com.example.cinema.database.SessaoDAO;
import com.example.cinema.model.CartaoFidelidade;
import com.example.cinema.model.Cliente;
import com.example.cinema.model.Ingresso;
import com.example.cinema.model.Sessao;
import java.util.ArrayList;
import java.util.List;

public class PagamentoActivity extends AppCompatActivity {

    private double total;
    private LinearLayout layoutQrCode;
    private TextView txtValorPix;

    // matriz 21x21 simulando um QR Code real (0=branco, 1=preto)
    private static final int[][] QR = {
            {1,1,1,1,1,1,1,0,1,0,1,0,1,0,1,1,1,1,1,1,1},
            {1,0,0,0,0,0,1,0,0,1,0,1,0,0,1,0,0,0,0,0,1},
            {1,0,1,1,1,0,1,0,1,0,1,0,1,0,1,0,1,1,1,0,1},
            {1,0,1,1,1,0,1,0,0,1,1,0,0,1,1,0,1,1,1,0,1},
            {1,0,1,1,1,0,1,0,1,1,0,1,1,0,1,0,1,1,1,0,1},
            {1,0,0,0,0,0,1,0,0,0,1,0,0,0,1,0,0,0,0,0,1},
            {1,1,1,1,1,1,1,0,1,0,1,0,1,0,1,1,1,1,1,1,1},
            {0,0,0,0,0,0,0,0,0,1,0,1,0,0,0,0,0,0,0,0,0},
            {1,0,1,1,0,1,1,1,0,0,1,1,0,1,1,0,1,0,1,1,0},
            {0,1,0,0,1,0,0,0,1,0,1,0,1,0,0,1,0,1,0,0,1},
            {1,0,1,0,1,1,1,0,1,1,0,1,1,0,1,0,1,1,0,1,0},
            {0,1,1,0,0,1,0,1,0,1,1,0,0,1,0,1,1,0,1,1,0},
            {1,0,0,1,1,0,1,0,1,0,1,1,1,0,1,0,0,1,0,0,1},
            {0,0,0,0,0,0,0,0,1,1,0,0,1,0,0,0,1,0,1,1,0},
            {1,1,1,1,1,1,1,0,0,0,1,0,1,1,1,0,0,1,0,0,1},
            {1,0,0,0,0,0,1,0,1,0,0,1,0,0,1,1,1,0,1,0,0},
            {1,0,1,1,1,0,1,0,0,1,1,0,1,0,0,0,1,1,0,1,1},
            {1,0,1,1,1,0,1,1,1,0,0,1,0,1,1,0,0,1,0,0,1},
            {1,0,1,1,1,0,1,0,1,1,1,0,1,0,0,1,1,0,1,1,0},
            {1,0,0,0,0,0,1,0,0,0,1,1,0,1,0,0,1,0,0,1,0},
            {1,1,1,1,1,1,1,0,1,0,0,1,1,0,1,1,0,1,1,0,1},
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pagamento);
        setTitle("Pagamento");

        int sessaoId = getIntent().getIntExtra("sessao_id", -1);
        ArrayList<String> assentos = getIntent().getStringArrayListExtra("assentos");
        total = getIntent().getDoubleExtra("total", 0);

        ((TextView) findViewById(R.id.txtTotalPagamento))
                .setText(String.format("R$ %.2f", total));

        layoutQrCode = findViewById(R.id.layoutQrCode);
        txtValorPix  = findViewById(R.id.txtValorPix);
        txtValorPix.setText(String.format("R$ %.2f", total));

        // desenha QR Code
        ImageView imgQr = findViewById(R.id.imgQrCode);
        imgQr.setImageBitmap(gerarQrBitmap(540));

        layoutQrCode.setVisibility(View.VISIBLE);

        RadioGroup radioGroup = findViewById(R.id.radioGroupPagamento);
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            layoutQrCode.setVisibility(
                    checkedId == R.id.radioPix ? View.VISIBLE : View.GONE);
        });

        findViewById(R.id.btnConfirmarPagamento).setOnClickListener(v -> {
            int radioId = radioGroup.getCheckedRadioButtonId();
            String metodo = "Pix";
            if (radioId == R.id.radioCredito)       metodo = "Cartao de credito";
            else if (radioId == R.id.radioDebito)   metodo = "Cartao de debito";
            else if (radioId == R.id.radioDinheiro) metodo = "Dinheiro";

            finalizarCompra(sessaoId, assentos, metodo);
        });
    }

    private Bitmap gerarQrBitmap(int tamanho) {
        int celulas = QR.length;
        int margem  = tamanho / 10;
        int area    = tamanho - margem * 2;
        int cel     = area / celulas;

        Bitmap bmp = Bitmap.createBitmap(tamanho, tamanho, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // fundo branco
        paint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, tamanho, tamanho, paint);

        // módulos
        paint.setColor(Color.BLACK);
        for (int row = 0; row < celulas; row++) {
            for (int col = 0; col < celulas; col++) {
                if (QR[row][col] == 1) {
                    float x = margem + col * cel;
                    float y = margem + row * cel;
                    canvas.drawRect(x, y, x + cel, y + cel, paint);
                }
            }
        }

        // borda discreta
        paint.setColor(Color.LTGRAY);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        canvas.drawRect(1, 1, tamanho - 1, tamanho - 1, paint);

        return bmp;
    }

    private void finalizarCompra(int sessaoId, List<String> assentos, String metodo) {
        Sessao sessao = null;
        for (Sessao s : new SessaoDAO(this).listarTodas()) {
            if (s.getId() == sessaoId) { sessao = s; break; }
        }
        if (sessao == null) return;

        ClienteDAO clienteDAO = new ClienteDAO(this);
        List<Cliente> clientes = clienteDAO.listarTodos();
        if (clientes.isEmpty()) {
            Toast.makeText(this, "Crie seu perfil primeiro!", Toast.LENGTH_LONG).show();
            return;
        }

        Cliente cliente = clientes.get(0);
        IngressoDAO ingressoDAO = new IngressoDAO(this);
        double valorPorAssento = total / assentos.size();

        for (String assento : assentos) {
            String tipo = valorPorAssento < sessao.getPrecoBase()
                    ? "Meia-entrada" : "Inteira";
            ingressoDAO.inserir(new Ingresso(
                    sessaoId, cliente.getId(), assento, valorPorAssento, tipo));
        }

        // pontua cartao fidelidade
        CartaoFidelidade cartao = clienteDAO.buscarCartaoPorCliente(cliente.getId());
        if (cartao != null) {
            cartao.adicionarPontos(assentos.size() * 10);
            clienteDAO.atualizarPontos(cliente.getId(), cartao.getPontos());
        }

        Intent intent = new Intent(this, ConfirmacaoActivity.class);
        intent.putExtra("filme", sessao.getNomeFilme());
        intent.putExtra("data", sessao.getData());
        intent.putExtra("hora", sessao.getHorario());
        intent.putStringArrayListExtra("assentos", new ArrayList<>(assentos));
        intent.putExtra("total", total);
        intent.putExtra("metodo", metodo);
        intent.putExtra("pontos", assentos.size() * 10);
        intent.putExtra("bilheteria", metodo.equals("Dinheiro"));
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}