package com.example.cinema;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.adapter.FilmeSessionAdapter;
import com.example.cinema.database.FilmeDAO;
import com.example.cinema.database.SessaoDAO;
import com.example.cinema.model.Filme;
import com.example.cinema.model.Sessao;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<Filme> filmes = new FilmeDAO(requireContext()).listarTodos();
        List<Sessao> sessoes = new SessaoDAO(requireContext()).listarTodas();

        RecyclerView recycler = view.findViewById(R.id.recyclerHome);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(new FilmeSessionAdapter(filmes, sessoes, requireActivity()));
    }
}