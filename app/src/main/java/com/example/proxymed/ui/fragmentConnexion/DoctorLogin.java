package com.example.proxymed.ui.fragmentConnexion;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.databinding.FragmentDoctorLoginBinding;
import com.example.proxymed.ui.DoctorPage;
import com.example.proxymed.ui.fragmentConnexion.DoctorSession;   // ✅ IMPORT IMPORTANT
import com.example.proxymed.viewmodel.DoctorViewModel;

public class DoctorLoginFragment extends Fragment {

    private FragmentDoctorLoginBinding binding;
    private DoctorViewModel viewModel;

    public DoctorLoginFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentDoctorLoginBinding.inflate(inflater, container, false);

        // ViewModel
        viewModel = new ViewModelProvider(this).get(DoctorViewModel.class);

        binding.btnConnectDoctor.setOnClickListener(v -> signIn());

        return binding.getRoot();
    }

    private void signIn() {

        String numero = binding.etNumeroPraticien.getText().toString().trim().toUpperCase();

        if (TextUtils.isEmpty(numero)) {
            Toast.makeText(requireContext(),
                    "Entrez votre numéro de praticien",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Désactiver bouton pour éviter double clic
        binding.btnConnectDoctor.setEnabled(false);

        viewModel.signInByNumero(numero, doctor -> {

            // ✅ si le fragment n'est plus attaché, on ne fait rien
            if (!isAdded() || binding == null) return;

            // Réactiver bouton
            binding.btnConnectDoctor.setEnabled(true);

            if (doctor == null) {
                Toast.makeText(requireContext(),
                        "Médecin introuvable",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Sauvegarder session médecin
            DoctorSession.save(requireContext(), doctor.getId());

            Toast.makeText(requireContext(),
                    "Bienvenue Dr " + doctor.getPrenom() + " " + doctor.getNom(),
                    Toast.LENGTH_SHORT).show();

            // ✅ Ouvrir DoctorPage
            Intent intent = new Intent(requireContext(), DoctorPage.class);
            startActivity(intent);

            // ✅ Fermer l'activité Authentification
            requireActivity().finish();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}