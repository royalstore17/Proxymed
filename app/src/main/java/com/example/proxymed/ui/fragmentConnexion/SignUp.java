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
import com.example.proxymed.data.dto.SignUpDto;
import com.example.proxymed.databinding.SignUpBinding;
import com.example.proxymed.viewmodel.AuthentificationViewModel;

public class SignUp extends Fragment {

    private SignUpBinding binder;
    private AuthentificationViewModel viewModel;

    public SignUp() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binder = DataBindingUtil.inflate(inflater, R.layout.sign_up, container, false);

        viewModel = new ViewModelProvider(requireActivity()).get(AuthentificationViewModel.class);

        viewModel.errorLiveData.observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.trim().isEmpty()) {
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.nurseLiveData.observe(getViewLifecycleOwner(), nurse -> {
            if (nurse != null) {
                Toast.makeText(getContext(), "Compte créé", Toast.LENGTH_SHORT).show();
                viewModel.nurseLiveData.setValue(null);
                requireActivity().onBackPressed();
            }
        });

        binder.btnBackToSignIn.setOnClickListener(v -> requireActivity().onBackPressed());

        binder.btnCreateAccount.setOnClickListener(v -> {

            String nom = binder.editNom.getText().toString().trim();
            String prenom = binder.editPrenom.getText().toString().trim();
            String adresse = binder.editAdresse.getText().toString().trim();
            String email = binder.editEmail.getText().toString().trim();
            String telephone = binder.editTelephone.getText().toString().trim();
            String password = binder.editPassword.getText().toString().trim();

            SignUpDto dto = new SignUpDto(nom, prenom, adresse, email, telephone, password);
            viewModel.signup(dto);
        });

        return binder.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binder = null;
    }
}