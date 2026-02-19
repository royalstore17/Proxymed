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

public class LoginFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_login, container, false);

        Button btLogin = view.findViewById(R.id.btLogin);

        UserViewModel viewModel = new ViewModelProvider(this).get(UserViewModel.class);


        btLogin.setOnClickListener(v -> {
            EditText etEmail = view.findViewById(R.id.etEmail);
            EditText etPassword = view.findViewById(R.id.etPassword);
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();

            TextView errorText = view.findViewById(R.id.tvError);

            viewModel.login(email, password, user -> {
                requireActivity().runOnUiThread(() -> {
                    if(user != null) {
                        startActivity(new Intent(getContext(), NurseActivity.class)); //si ca marche on va a l'activité des nurse
                    } else {
                        errorText.setVisibility(View.VISIBLE);
                        etEmail.setText("");
                        etPassword.setText("");
                    }
                });
            });
        });

        // Inflate the layout for this fragment
        return view;
    }
}