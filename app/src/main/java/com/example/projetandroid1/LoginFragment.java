package com.example.projetandroid1;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.projetandroid1.data.UserViewModel;
import com.example.projetandroid1.databinding.FragmentLoginBinding;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentLoginBinding.inflate(inflater, container, false);

        UserViewModel viewModel = new ViewModelProvider(this).get(UserViewModel.class);


        binding.btLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString();
            String password = binding.etPassword.getText().toString();

            viewModel.login(email, password, user -> {
                requireActivity().runOnUiThread(() -> {
                    if(user != null) {
                        startActivity(new Intent(getContext(), NurseActivity.class)); //si ca marche on va a l'activité des nurse
                    } else {
                        binding.tvError.setVisibility(View.VISIBLE);
                        binding.etEmail.setText("");
                        binding.etPassword.setText("");
                    }
                });
            });
        });

        binding.tvForgetPassword.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), ForgetPasswordActivity.class));
        });

        // Inflate the layout for this fragment
        return binding.getRoot();
    }
}