package com.example.proxymed.ui.fragmentNurse;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import com.example.proxymed.databinding.ProfilBinding;
import com.example.proxymed.ui.Authentification;
import com.example.proxymed.viewmodel.ProfilViewModel;

public class Profil extends Fragment {

    private ProfilBinding binding;
    private ProfilViewModel viewModel;

    public Profil() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = ProfilBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(ProfilViewModel.class);

        loadProfile();

        binding.btnLogoutProfile.setOnClickListener(v -> logout());

        return binding.getRoot();
    }

    private void loadProfile() {

        SharedPreferences prefs =
                PreferenceManager.getDefaultSharedPreferences(requireContext());

        int nurseId = prefs.getInt("CONNECTED_NURSE_ID", -1);

        if (nurseId == -1) {
            Toast.makeText(requireContext(),
                    "Aucun utilisateur connecté.",
                    Toast.LENGTH_SHORT).show();
            logout();
            return;
        }

        viewModel.getNurseById(nurseId, nurse -> {

            if (binding == null) return;

            if (nurse == null) {
                Toast.makeText(requireContext(),
                        "Profil introuvable.",
                        Toast.LENGTH_SHORT).show();
                logout();
                return;
            }

            binding.txName.setText("Nom: " + safe(nurse.getPrenom()) + " " + safe(nurse.getNom()));
            binding.txEmail.setText("Courriel: " + safe(nurse.getEmail()));
            binding.txPhone.setText("Téléphone: " + safe(nurse.getTelephone()));
            binding.txAddress.setText("Adresse: " + safe(nurse.getAdresse()));
        });
    }

    private void logout() {

        SharedPreferences prefs =
                PreferenceManager.getDefaultSharedPreferences(requireContext());

        prefs.edit().remove("CONNECTED_NURSE_ID").apply();

        Intent intent = new Intent(requireContext(), Authentification.class);
        startActivity(intent);
        requireActivity().finish();
    }

    private String safe(String s) {
        return (s == null || s.trim().isEmpty()) ? "—" : s.trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}