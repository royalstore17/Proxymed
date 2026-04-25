package com.example.proxymed.ui.fragmentConnexion;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.R;
import com.example.proxymed.data.dto.ResetPasswordDto;
import com.example.proxymed.databinding.ResetPasswordBinding;
import com.example.proxymed.viewmodel.AuthentificationViewModel;

public class ResetPassword extends Fragment {
    private ResetPasswordBinding binder;
    private AuthentificationViewModel viewModel;

    public ResetPassword() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        binder = DataBindingUtil.inflate(inflater, R.layout.reset_password, container, false);

        viewModel = new ViewModelProvider(requireActivity()).get(AuthentificationViewModel.class);

        // Observer les messages
        viewModel.errorLiveData.observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.trim().isEmpty()) {
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.successLiveData.observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                Toast.makeText(getContext(), "Mot de passe mis à jour", Toast.LENGTH_SHORT).show();
                requireActivity().onBackPressed();
            }
        });

        // Retour vers SignIn
        binder.btnBackToSignIn2.setOnClickListener(v -> requireActivity().onBackPressed());

        // Bouton réinitialisation
        binder.btnResetPassword.setOnClickListener(v -> {

            String email = binder.editEmail.getText().toString().trim();
            String newPassword = binder.editNewPassword.getText().toString().trim();
            String confirmPassword = binder.editConfirmPassword.getText().toString().trim();

            // Construire le DTO et appeler le ViewModel
            ResetPasswordDto dto = new ResetPasswordDto(email, newPassword, confirmPassword);
            viewModel.resetPassword(dto.email, dto.newPassword);
        });

        return binder.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binder = null;
    }
}