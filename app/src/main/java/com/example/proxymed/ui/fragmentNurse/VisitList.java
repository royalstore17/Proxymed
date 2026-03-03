package com.example.proxymed.ui.fragmentNurse;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.databinding.VisitListBinding;
import com.example.proxymed.ui.VisitForm;
import com.example.proxymed.VisitAdapter;
import com.example.proxymed.viewmodel.VisitListViewModel;

import java.util.ArrayList;
import java.util.List;

public class VisitList extends Fragment {

    private VisitListBinding binding;
    private VisitListViewModel viewModel;
    private VisitAdapter adapter;

    private final List<Visit> visits = new ArrayList<>();

    public VisitList() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = VisitListBinding.inflate(inflater, container, false);

        viewModel = new ViewModelProvider(this).get(VisitListViewModel.class);

        // RecyclerView
        binding.rvVisits.setLayoutManager(new LinearLayoutManager(binding.getRoot().getContext()));

        // Adapter + suppression (appui long)
        adapter = new VisitAdapter(visits, position -> {
            Visit visit = adapter.getItem(position);

            new AlertDialog.Builder(requireContext())
                    .setTitle("Supprimer la visite")
                    .setMessage("Voulez-vous supprimer cette visite ?")
                    .setPositiveButton("Supprimer", (dialog, which) -> {
                        viewModel.delete(visit, this::reloadData);
                    })
                    .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        binding.rvVisits.setAdapter(adapter);

        reloadData();

        // Bouton + : ouvrir l'activité formulaire
        binding.fabAddVisit.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), VisitForm.class);
            startActivity(intent);
        });

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        reloadData();
    }
    private void reloadData() {
        viewModel.getAllVisits(result -> {
            if (binding == null) return;

            visits.clear();
            if (result != null) visits.addAll(result);

            adapter.notifyDataSetChanged();
            updateEmptyState(visits.isEmpty());
        });
    }

    private void updateEmptyState(boolean isEmpty) {
        if (binding == null) return;

        binding.tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvVisits.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}