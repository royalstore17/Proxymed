package com.example.proxymed.ui.fragmentDoctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.proxymed.databinding.FragmentDoctorProfileBinding;
import com.example.proxymed.ui.Authentification;
import com.example.proxymed.ui.fragmentConnexion.DoctorSession;

public class DoctorProfile extends Fragment {

    private FragmentDoctorProfileBinding binding;

    public DoctorProfile() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentDoctorProfileBinding.inflate(inflater, container, false);

        int doctorId = DoctorSession.get(requireContext());
        binding.tvDoctorInfo.setText("Doctor ID: " + doctorId);

        binding.btnLogoutDoctor.setOnClickListener(v -> {
            DoctorSession.clear(requireContext());
            Intent i = new Intent(requireContext(), Authentification.class);
            startActivity(i);
            requireActivity().finish();
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}