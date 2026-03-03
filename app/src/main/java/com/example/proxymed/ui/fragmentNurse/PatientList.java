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

import com.example.proxymed.data.entity.Patient;
import com.example.proxymed.databinding.PatientListBinding;
import com.example.proxymed.ui.PatientForm;
import com.example.proxymed.ui.nurse.PatientAdapter;
import com.example.proxymed.viewmodel.PatientListViewModel;

import java.util.ArrayList;
import java.util.List;

public class PatientList extends Fragment {

    private PatientListBinding binding;
    private PatientListViewModel viewModel;
    private PatientAdapter adapter;

    private final List<Patient> patients = new ArrayList<>();

    public PatientList() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = PatientListBinding.inflate(inflater, container, false);

        // ViewModel
        viewModel = new ViewModelProvider(this).get(PatientListViewModel.class);

        // RecyclerView
        binding.rvPatients.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        // Adapter + suppression (appui long)
        adapter = new PatientAdapter(patients, position -> {

            Patient patient = adapter.getItem(position);

            new AlertDialog.Builder(requireContext())
                    .setTitle("Supprimer le patient")
                    .setMessage("Voulez-vous supprimer ce patient ?")
                    .setPositiveButton("Supprimer", (dialog, which) ->
                            viewModel.delete(patient, this::reloadData)
                    )
                    .setNegativeButton("Annuler", (dialog, which) ->
                            dialog.dismiss()
                    )
                    .show();
        });

        binding.rvPatients.setAdapter(adapter);

        // Charger les patients
        reloadData();

        // Bouton + ouvrir PatientForm
        binding.fabAddPatient.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), PatientForm.class);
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

        viewModel.getAllPatients(result -> {

            if (binding == null) return;

            patients.clear();

            if (result != null) {
                patients.addAll(result);
            }

            adapter.notifyDataSetChanged();
            updateEmptyState(patients.isEmpty());
        });
    }

    private void updateEmptyState(boolean isEmpty) {

        if (binding == null) return;

        binding.tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvPatients.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}