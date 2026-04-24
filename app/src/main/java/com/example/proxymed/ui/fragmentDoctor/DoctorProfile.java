package com.example.proxymed.ui.fragmentDoctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.data.entity.Doctor;
import com.example.proxymed.databinding.FragmentDoctorProfileBinding;
import com.example.proxymed.ui.Authentification;
import com.example.proxymed.ui.fragmentConnexion.DoctorSession;
import com.example.proxymed.viewmodel.DoctorViewModel;

public class DoctorProfile extends Fragment {

    private FragmentDoctorProfileBinding binding;
    private DoctorViewModel viewModel;
    private Doctor currentDoctor;

    public DoctorProfile() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentDoctorProfileBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(DoctorViewModel.class);

        viewModel.getDoctor().observe(getViewLifecycleOwner(), doctor -> {
            if (!isAdded() || binding == null) return;
            if (doctor == null) {
                Toast.makeText(requireContext(), "Profil introuvable.", Toast.LENGTH_SHORT).show();
                return;
            }
            currentDoctor = doctor;
            binding.tvNumeroPraticien.setText(safe(doctor.getNumeroPraticien()));
            binding.etPrenom.setText(safe(doctor.getPrenom()));
            binding.etNom.setText(safe(doctor.getNom()));
            binding.etSpecialite.setText(safe(doctor.getSpecialite()));
        });

        viewModel.getUpdateResult().observe(getViewLifecycleOwner(), ok -> {
            if (ok == null || !isAdded() || binding == null) return;
            viewModel.clearUpdateResult();
            if (ok) {
                Toast.makeText(requireContext(), "Profil mis à jour.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Échec de la mise à jour.", Toast.LENGTH_SHORT).show();
            }
        });

        int doctorId = DoctorSession.get(requireContext());
        viewModel.loadDoctorById(doctorId);

        binding.btnSaveDoctor.setOnClickListener(v -> saveProfile());

        binding.btnLogoutDoctor.setOnClickListener(v -> {
            DoctorSession.clear(requireContext());
            startActivity(new Intent(requireContext(), Authentification.class));
            requireActivity().finish();
        });

        return binding.getRoot();
    }

    private void saveProfile() {
        if (currentDoctor == null) return;

        String prenom = binding.etPrenom.getText().toString().trim();
        String nom = binding.etNom.getText().toString().trim();
        String specialite = binding.etSpecialite.getText().toString().trim();

        if (prenom.isEmpty() || nom.isEmpty()) {
            Toast.makeText(requireContext(), "Le nom et le prénom sont obligatoires.", Toast.LENGTH_SHORT).show();
            return;
        }

        currentDoctor.setPrenom(prenom);
        currentDoctor.setNom(nom);
        currentDoctor.setSpecialite(specialite);

        viewModel.updateDoctor(currentDoctor);
    }

    private String safe(String s) { return (s == null || s.trim().isEmpty()) ? "—" : s.trim(); }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
