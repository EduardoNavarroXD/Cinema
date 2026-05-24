package com.example.cinema;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.cinema.database.ClienteDAO;
import com.example.cinema.database.IngressoDAO;
import com.example.cinema.model.CartaoFidelidade;
import com.example.cinema.model.Cliente;
import java.util.List;

public class PerfilFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        carregarPerfil(view);

        view.findViewById(R.id.btnEditarPerfil).setOnClickListener(v -> mostrarDialogEditar());
    }

    private void carregarPerfil(View view) {
        ClienteDAO dao = new ClienteDAO(requireContext());
        List<com.example.cinema.model.Cliente> clientes = dao.listarTodos();

        if (clientes.isEmpty()) {
            mostrarDialogCriarPerfil();
            return;
        }

        Cliente cliente = clientes.get(0);
        CartaoFidelidade cartao = dao.buscarCartaoPorCliente(cliente.getId());

        // iniciais do avatar
        String[] partes = cliente.getNome().split(" ");
        String iniciais = partes.length >= 2
                ? String.valueOf(partes[0].charAt(0)) + partes[1].charAt(0)
                : String.valueOf(partes[0].charAt(0));

        ((TextView) view.findViewById(R.id.txtAvatar)).setText(iniciais.toUpperCase());
        ((TextView) view.findViewById(R.id.txtNomePerfil)).setText(cliente.getNome());
        ((TextView) view.findViewById(R.id.txtEmailPerfil)).setText(cliente.getEmail());
        ((TextView) view.findViewById(R.id.txtTelefonePerfil)).setText(cliente.getTelefone());

        int pontos = cartao != null ? cartao.getPontos() : 0;
        String numCartao = cartao != null ? cartao.getNumero() : "—";
        int totalFilmes = new IngressoDAO(requireContext())
                .listarPorCliente(cliente.getId()).size();

        ((TextView) view.findViewById(R.id.txtPontos)).setText(String.valueOf(pontos));
        ((TextView) view.findViewById(R.id.txtTotalFilmes)).setText(String.valueOf(totalFilmes));
        ((TextView) view.findViewById(R.id.txtNumCartao)).setText(numCartao);
    }

    private void mostrarDialogEditar() {
        ClienteDAO dao = new ClienteDAO(requireContext());
        List<Cliente> clientes = dao.listarTodos();
        if (clientes.isEmpty()) return;
        Cliente cliente = clientes.get(0);

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 20, 60, 20);

        EditText etNome = new EditText(requireContext());
        etNome.setHint("Nome");
        etNome.setText(cliente.getNome());
        layout.addView(etNome);

        EditText etEmail = new EditText(requireContext());
        etEmail.setHint("E-mail");
        etEmail.setText(cliente.getEmail());
        layout.addView(etEmail);

        EditText etTel = new EditText(requireContext());
        etTel.setHint("Telefone");
        etTel.setText(cliente.getTelefone());
        layout.addView(etTel);

        new AlertDialog.Builder(requireContext())
                .setTitle("Editar perfil")
                .setView(layout)
                .setPositiveButton("Salvar", (d, w) -> {
                    cliente.setNome(etNome.getText().toString().trim());
                    cliente.setEmail(etEmail.getText().toString().trim());
                    cliente.setTelefone(etTel.getText().toString().trim());
                    dao.atualizar(cliente);
                    carregarPerfil(requireView());
                    Toast.makeText(requireContext(), "Perfil atualizado!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogCriarPerfil() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 20, 60, 20);

        EditText etNome = new EditText(requireContext());
        etNome.setHint("Seu nome");
        layout.addView(etNome);

        EditText etEmail = new EditText(requireContext());
        etEmail.setHint("Seu e-mail");
        layout.addView(etEmail);

        EditText etTel = new EditText(requireContext());
        etTel.setHint("Telefone");
        layout.addView(etTel);

        new AlertDialog.Builder(requireContext())
                .setTitle("Criar seu perfil")
                .setCancelable(false)
                .setView(layout)
                .setPositiveButton("Criar", (d, w) -> {
                    String nome = etNome.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    if (nome.isEmpty() || email.isEmpty()) {
                        Toast.makeText(requireContext(), "Nome e e-mail obrigatorios!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ClienteDAO dao = new ClienteDAO(requireContext());
                    Cliente c = new Cliente(nome, email, etTel.getText().toString().trim());
                    long id = dao.inserir(c);
                    c.setId((int) id);
                    String num = "CIN-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                    dao.inserirCartao(new CartaoFidelidade((int) id, num));
                    carregarPerfil(requireView());
                })
                .show();
    }
}