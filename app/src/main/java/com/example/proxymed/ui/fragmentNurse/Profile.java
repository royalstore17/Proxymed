package com.example.proxymed.ui.fragmentNurse;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.databinding.ProfileBinding;
import com.example.proxymed.ui.Authentification;
import com.example.proxymed.viewmodel.ProfileViewModel;

public class Profile extends Fragment {

    private ProfileBinding binding;
    private ProfileViewModel viewModel;

    private int nurseId = -1;
    private Nurse currentNurse = null;

    public Profile() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = ProfileBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        nurseId = prefs.getInt("CONNECTED_NURSE_ID", -1);

        if (nurseId == -1) {
            Toast.makeText(requireContext(), "Aucun utilisateur connecté.", Toast.LENGTH_SHORT).show();
            logout();
            return binding.getRoot();
        }

        viewModel.getNurse().observe(getViewLifecycleOwner(), nurse -> {
            if (binding == null) return;
            if (nurse == null) {
                Toast.makeText(requireContext(), "Profil introuvable.", Toast.LENGTH_SHORT).show();
                logout();
                return;
            }
            currentNurse = nurse;
            binding.etPrenom.setText(safe(nurse.getPrenom()));
            binding.etNom.setText(safe(nurse.getNom()));
            binding.etEmail.setText(safe(nurse.getEmail()));
            binding.etTelephone.setText(safe(nurse.getTelephone()));
            binding.etAdresse.setText(safe(nurse.getAdresse()));
        });

        viewModel.getUpdateResult().observe(getViewLifecycleOwner(), ok -> {
            if (ok == null || binding == null) return;
            viewModel.clearUpdateResult();
            if (ok) {
                Toast.makeText(requireContext(), "Profil mis à jour", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Échec de la mise à jour.", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.loadNurse(nurseId);

        binding.btnLogoutProfile.setOnClickListener(v -> logout());
        binding.btnSaveProfile.setOnClickListener(v -> saveProfile());

        return binding.getRoot();
    }

    private void saveProfile() {
        if (currentNurse == null) return;

        String prenom = binding.etPrenom.getText().toString().trim();
        String nom = binding.etNom.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String tel = binding.etTelephone.getText().toString().trim();
        String adr = binding.etAdresse.getText().toString().trim();

        if (prenom.isEmpty() || nom.isEmpty() || email.isEmpty()) {
            Toast.makeText(requireContext(), "Nom, prénom et courriel sont obligatoires.", Toast.LENGTH_SHORT).show();
            return;
        }

        currentNurse.setPrenom(prenom);
        currentNurse.setNom(nom);
        currentNurse.setEmail(email);
        currentNurse.setTelephone(tel);
        currentNurse.setAdresse(adr);

        viewModel.updateProfile(currentNurse);
    }

    private void logout() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        prefs.edit().remove("CONNECTED_NURSE_ID").apply();
        startActivity(new Intent(requireContext(), Authentification.class));
        requireActivity().finish();
    }

    private String safe(String s) { return (s == null) ? "" : s; }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}