package com.example.cinema;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cinema.database.ClienteDAO;
import com.example.cinema.database.IngressoDAO;
import com.example.cinema.database.SessaoDAO;
import com.example.cinema.model.Cliente;
import com.example.cinema.model.Ingresso;
import com.example.cinema.model.Sessao;
import java.util.List;

public class IngressoActivity extends AppCompatActivity {

    private List<Sessao> sessoes;
    private List<Cliente> clientes;
    private TextView txtValor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ingresso);
        setTitle("Comprar Ingresso");

        sessoes = new SessaoDAO(this).listarTodas();
        clientes = new ClienteDAO(this).listarTodos();

        Spinner spinnerSessao  = findViewById(R.id.spinnerSessao);
        Spinner spinnerCliente = findViewById(R.id.spinnerCliente);
        Spinner spinnerTipo    = findViewById(R.id.spinnerTipo);
        EditText etAssento     = findViewById(R.id.etAssento);
        txtValor               = findViewById(R.id.txtValorFinal);
        Button btnComprar      = findViewById(R.id.btnComprar);

        if (sessoes.isEmpty() || clientes.isEmpty()) {
            Toast.makeText(this, "Cadastre filmes, sessões e clientes primeiro!",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ArrayAdapter<Sessao> sessaoAdapter = new ArrayAdapter<Sessao>(this,
                android.R.layout.simple_spinner_dropdown_item, sessoes) {
            @Override
            public String toString() { return ""; }
        };
        // exibe o nome do filme na sessão
        ArrayAdapter<String> sessaoNomes = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                sessoes.stream().map(s -> s.getNomeFilme() + " - " + s.getData() + " " + s.getHorario())
                        .toArray(String[]::new));
        spinnerSessao.setAdapter(sessaoNomes);

        ArrayAdapter<String> clienteNomes = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                clientes.stream().map(Cliente::getNome).toArray(String[]::new));
        spinnerCliente.setAdapter(clienteNomes);

        // atualiza valor ao mudar sessão ou tipo
        android.widget.AdapterView.OnItemSelectedListener atualizaValor =
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override public void onItemSelected(android.widget.AdapterView<?> p, android.view.View v, int pos, long id) { calcularValor(spinnerSessao, spinnerTipo); }
                    @Override public void onNothingSelected(android.widget.AdapterView<?> p) {}
                };
        spinnerSessao.setOnItemSelectedListener(atualizaValor);
        spinnerTipo.setOnItemSelectedListener(atualizaValor);

        btnComprar.setOnClickListener(v -> {
            String assento = etAssento.getText().toString().trim();
            if (assento.isEmpty()) {
                Toast.makeText(this, "Informe o assento!", Toast.LENGTH_SHORT).show();
                return;
            }

            int posSessao  = spinnerSessao.getSelectedItemPosition();
            int posCliente = spinnerCliente.getSelectedItemPosition();
            String tipo    = spinnerTipo.getSelectedItem().toString();

            Sessao sessao   = sessoes.get(posSessao);
            Cliente cliente = clientes.get(posCliente);
            double valor    = tipo.equals("Meia-entrada")
                    ? sessao.getPrecoBase() / 2 : sessao.getPrecoBase();

            Ingresso ingresso = new Ingresso(sessao.getId(), cliente.getId(), assento, valor, tipo);
            new IngressoDAO(this).inserir(ingresso);

            // adiciona 10 pontos ao cartão fidelidade
            ClienteDAO clienteDAO = new ClienteDAO(this);
            com.example.cinema.model.CartaoFidelidade cartao =
                    clienteDAO.buscarCartaoPorCliente(cliente.getId());
            if (cartao != null) {
                cartao.adicionarPontos(10);
                clienteDAO.atualizarPontos(cliente.getId(), cartao.getPontos());
            }

            Toast.makeText(this,
                    "Ingresso comprado! Assento " + assento + " — R$ " + String.format("%.2f", valor),
                    Toast.LENGTH_LONG).show();
            finish();
        });
    }

    private void calcularValor(Spinner spinnerSessao, Spinner spinnerTipo) {
        int pos = spinnerSessao.getSelectedItemPosition();
        if (pos < 0 || pos >= sessoes.size()) return;
        double preco = sessoes.get(pos).getPrecoBase();
        String tipo  = spinnerTipo.getSelectedItem() != null
                ? spinnerTipo.getSelectedItem().toString() : "Inteira";
        double valor = tipo.equals("Meia-entrada") ? preco / 2 : preco;
        txtValor.setText(String.format("Valor: R$ %.2f", valor));
    }
}