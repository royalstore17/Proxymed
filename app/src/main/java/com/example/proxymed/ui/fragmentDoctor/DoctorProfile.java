package com.example.proxymed.ui.fragmentDoctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.databinding.FragmentDoctorProfileBinding;
import com.example.proxymed.ui.Authentification;
import com.example.proxymed.ui.fragmentConnexion.DoctorSession;
import com.example.proxymed.viewmodel.DoctorViewModel;

public class DoctorProfile extends Fragment {

    private FragmentDoctorProfileBinding binding;
    private DoctorViewModel viewModel;

    public DoctorProfile() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentDoctorProfileBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(DoctorViewModel.class);

        viewModel.getDoctor().observe(getViewLifecycleOwner(), doctor -> {
            if (doctor == null || !isAdded() || binding == null) return;
            String info = doctor.getPrenom() + " " + doctor.getNom()
                    + "\nSpécialité : " + safe(doctor.getSpecialite())
                    + "\nN° Praticien : " + safe(doctor.getNumeroPraticien());
            binding.tvDoctorInfo.setText(info);
        });

        int doctorId = DoctorSession.get(requireContext());
        viewModel.loadDoctorById(doctorId);

        binding.btnLogoutDoctor.setOnClickListener(v -> {
            DoctorSession.clear(requireContext());
            startActivity(new Intent(requireContext(), Authentification.class));
            requireActivity().finish();
        });

        return binding.getRoot();
    }

    private String safe(String s) { return (s == null || s.trim().isEmpty()) ? "—" : s.trim(); }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}