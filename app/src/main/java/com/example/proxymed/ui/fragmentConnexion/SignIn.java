package com.example.proxymed.ui.fragmentConnexion;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import com.example.proxymed.R;
import com.example.proxymed.data.dto.SignInDto;
import com.example.proxymed.databinding.SignInBinding;
import com.example.proxymed.ui.Authentification;
import com.example.proxymed.ui.NursePage;
import com.example.proxymed.viewmodel.AuthentificationViewModel;

public class SignIn extends Fragment {

    private SignInBinding binder;
    private AuthentificationViewModel viewModel;
    private boolean alreadyNavigated = false;

    public SignIn() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binder = DataBindingUtil.inflate(inflater, R.layout.sign_in, container, false);

        // ViewModel partagé avec l'activité
        viewModel = new ViewModelProvider(requireActivity()).get(AuthentificationViewModel.class);

        // Observer les messages
        viewModel.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.trim().isEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSignedInNurse().observe(getViewLifecycleOwner(), nurse -> {
            if (nurse != null && !alreadyNavigated) {

                alreadyNavigated = true;
                SharedPreferences prefs =
                        PreferenceManager.getDefaultSharedPreferences(requireContext());

                prefs.edit().putInt("CONNECTED_NURSE_ID", nurse.getId()).apply();

                Toast.makeText(requireContext(),
                        "Bienvenue " + nurse.getPrenom() + " " + nurse.getNom(),
                        Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(requireContext(), NursePage.class);
                startActivity(intent);
                requireActivity().finish();
            }
        });

        // Navigation vers SignUp
        binder.btnGoToSignUp.setOnClickListener(v ->
                ((Authentification) requireActivity()).switchFragment(new SignUp(), true)
        );

        // Navigation vers ResetPassword
        binder.tvForgotPassword.setOnClickListener(v ->
                ((Authentification) requireActivity()).switchFragment(new ResetPassword(), true)
        );
        binder.btnSignInMed.setOnClickListener(v ->
                ((Authentification) requireActivity()).switchFragment(new DoctorLogin(), true)
        );

        // Bouton Connexion
        binder.btnSignIn.setOnClickListener(v -> {
            String email = binder.etEmail.getText().toString().trim();
            String password = binder.etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(),
                        "Veuillez entrer votre courriel et mot de passe.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            SignInDto dto = new SignInDto(email, password);
            viewModel.signIn(dto);
        });

        return binder.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binder = null;
    }
}