package com.example.proxymed.ui.fragmentNurse;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.proxymed.ui.VisitAdapter;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.databinding.VisitListBinding;
import com.example.proxymed.ui.VisitForm;
import com.example.proxymed.viewmodel.VisitListViewModel;

import java.util.ArrayList;
import java.util.List;

public class VisitList extends Fragment {

    private VisitListBinding binding;
    private VisitListViewModel viewModel;
    private VisitAdapter adapter;
    private final List<Visit> visits = new ArrayList<>();
    private int nurseId = 1;

    public VisitList() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = VisitListBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(VisitListViewModel.class);

        // Récupérer le vrai nurseId depuis les SharedPreferences
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        nurseId = prefs.getInt("CONNECTED_NURSE_ID", 1);

        binding.rvVisits.setLayoutManager(new LinearLayoutManager(binding.getRoot().getContext()));

        adapter = new VisitAdapter(
                visits,
                // Clic simple → modifier la visite
                position -> {
                    Visit visit = adapter.getItem(position);
                    Intent intent = new Intent(requireContext(), VisitForm.class);
                    intent.putExtra(VisitForm.EXTRA_VISIT_ID, visit.getId());
                    startActivity(intent);
                },
                // Appui long → supprimer
                position -> {
                    Visit visit = adapter.getItem(position);
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Supprimer la visite")
                            .setMessage("Voulez-vous supprimer cette visite ?")
                            .setPositiveButton("Supprimer", (dialog, which) ->
                                    viewModel.deleteVisit(visit.getId()))
                            .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                            .show();
                }
        );
        binding.rvVisits.setAdapter(adapter);

        viewModel.visitsLiveData.observe(getViewLifecycleOwner(), result -> {
            if (binding == null) return;
            visits.clear();
            if (result != null) visits.addAll(result);
            adapter.notifyDataSetChanged();
            updateEmptyState(visits.isEmpty());
        });

        android.util.Log.d("VisitList", "Loading visits for nurseId: " + nurseId);
        viewModel.loadVisits(nurseId);

        binding.fabAddVisit.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), VisitForm.class))
        );

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.loadVisits(nurseId);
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