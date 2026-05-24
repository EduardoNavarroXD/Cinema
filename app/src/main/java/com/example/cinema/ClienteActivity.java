package com.example.cinema;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.adapter.ClienteAdapter;
import com.example.cinema.database.ClienteDAO;
import com.example.cinema.model.CartaoFidelidade;
import com.example.cinema.model.Cliente;
import java.util.List;
import java.util.UUID;

public class ClienteActivity extends AppCompatActivity {

    private ClienteDAO dao;
    private ClienteAdapter adapter;
    private List<Cliente> clientes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cliente);
        setTitle("Clientes");

        dao = new ClienteDAO(this);
        clientes = dao.listarTodos();

        RecyclerView recycler = findViewById(R.id.recyclerClientes);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClienteAdapter(clientes, cliente -> {
            new AlertDialog.Builder(this)
                    .setTitle("Remover Cliente")
                    .setMessage("Deseja remover " + cliente.getNome() + "?")
                    .setPositiveButton("Remover", (d, w) -> {
                        dao.excluir(cliente.getId());
                        clientes.remove(cliente);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, "Cliente removido!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddCliente).setOnClickListener(v -> mostrarDialogAddCliente());
    }

    public void atualizar(Cliente cliente) {
        // Usa o DAO para atualizar no banco de dados
        dao.atualizar(cliente);
        
        // Atualiza a lista local e a interface
        clientes.clear();
        clientes.addAll(dao.listarTodos());
        adapter.notifyDataSetChanged();
    }

    private void mostrarDialogAddCliente() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 20, 60, 20);

        EditText etNome = new EditText(this);
        etNome.setHint("Nome completo");
        layout.addView(etNome);

        EditText etEmail = new EditText(this);
        etEmail.setHint("E-mail");
        etEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        layout.addView(etEmail);

        EditText etTelefone = new EditText(this);
        etTelefone.setHint("Telefone");
        etTelefone.setInputType(InputType.TYPE_CLASS_PHONE);
        layout.addView(etTelefone);

        new AlertDialog.Builder(this)
                .setTitle("Novo Cliente")
                .setView(layout)
                .setPositiveButton("Salvar", (d, w) -> {
                    String nome = etNome.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    String telefone = etTelefone.getText().toString().trim();

                    if (nome.isEmpty() || email.isEmpty()) {
                        Toast.makeText(this, "Nome e e-mail são obrigatórios!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Cliente cliente = new Cliente(nome, email, telefone);
                    long id = dao.inserir(cliente);
                    cliente.setId((int) id);

                    // cria cartão fidelidade automaticamente
                    String numeroCartao = "CIN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                    CartaoFidelidade cartao = new CartaoFidelidade((int) id, numeroCartao);
                    dao.inserirCartao(cartao);

                    clientes.add(cliente);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Cliente cadastrado! Cartão: " + numeroCartao,
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();

    }
}