package com.example.cinema;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.adapter.MeuIngressoAdapter;
import com.example.cinema.database.ClienteDAO;
import com.example.cinema.database.IngressoDAO;
import com.example.cinema.model.Cliente;
import com.example.cinema.model.Ingresso;
import java.util.List;

public class IngressosFragment extends Fragment {

    private RecyclerView recycler;
    private TextView txtVazio;
    private List<Ingresso> ingressos;
    private MeuIngressoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ingressos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recycler  = view.findViewById(R.id.recyclerIngressos);
        txtVazio  = view.findViewById(R.id.txtVazioIngressos);

        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));

        carregarIngressos();

        view.findViewById(R.id.btnLimparIngressos).setOnClickListener(v -> {
            if (ingressos == null || ingressos.isEmpty()) {
                Toast.makeText(requireContext(),
                        "Nenhum ingresso para limpar!", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(requireContext())
                    .setTitle("Limpar ingressos")
                    .setMessage("Deseja remover todos os seus ingressos?")
                    .setPositiveButton("Limpar", (d, w) -> {
                        List<Cliente> clientes =
                                new ClienteDAO(requireContext()).listarTodos();
                        if (!clientes.isEmpty()) {
                            new IngressoDAO(requireContext())
                                    .limparPorCliente(clientes.get(0).getId());
                            carregarIngressos();
                            Toast.makeText(requireContext(),
                                    "Ingressos removidos!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void carregarIngressos() {
        List<Cliente> clientes = new ClienteDAO(requireContext()).listarTodos();
        int clienteId = clientes.isEmpty() ? 1 : clientes.get(0).getId();

        ingressos = new IngressoDAO(requireContext()).listarPorCliente(clienteId);

        if (ingressos.isEmpty()) {
            txtVazio.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            txtVazio.setVisibility(View.GONE);
            recycler.setVisibility(View.VISIBLE);
            adapter = new MeuIngressoAdapter(ingressos, requireContext());
            recycler.setAdapter(adapter);
        }
    }
}