package com.example.cinema;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.adapter.MeuIngressoAdapter;
import com.example.cinema.database.IngressoDAO;
import com.example.cinema.model.Ingresso;
import java.util.List;

public class IngressosFragment extends Fragment {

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

        // usa o primeiro cliente como usuário logado (id=1)
        List<Ingresso> ingressos = new IngressoDAO(requireContext()).listarPorCliente(1);

        RecyclerView recycler = view.findViewById(R.id.recyclerIngressos);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));

        TextView txtVazio = view.findViewById(R.id.txtVazioIngressos);

        if (ingressos.isEmpty()) {
            txtVazio.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            txtVazio.setVisibility(View.GONE);
            recycler.setAdapter(new MeuIngressoAdapter(ingressos, requireContext()));
        }
    }
}