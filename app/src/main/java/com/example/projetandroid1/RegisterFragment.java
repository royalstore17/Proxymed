package com.example.projetandroid1;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.projetandroid1.data.User;
import com.example.projetandroid1.data.UserViewModel;

public class RegisterFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        View view = inflater.inflate(R.layout.fragment_register, container, false);

        Button btRegister = view.findViewById(R.id.btRegister);
        //champs
        EditText etFirstName = view.findViewById(R.id.etNewFirstName);
        EditText etLastName = view.findViewById(R.id.etNewLastName);
        EditText etNewPassword = view.findViewById(R.id.etNewPassword);
        EditText etNewConfirmPassword = view.findViewById(R.id.etNewConfirmPassword);
        EditText etEmail = view.findViewById(R.id.etEmail);
        EditText etPhoneNumber = view.findViewById(R.id.etPhoneNumber);

        TextView tvError = view.findViewById(R.id.tvError);
        TextView tvSuccess = view.findViewById(R.id.tvSuccess);


        UserViewModel viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        btRegister.setOnClickListener(v -> { //au clic on enregistre
            tvSuccess.setVisibility(view.GONE);
            tvError.setVisibility(view.GONE);

            if(etNewPassword.getText().toString().equals(etNewConfirmPassword.getText().toString())) {
                User user = new User();
                user.first_name = etFirstName.getText().toString();
                user.last_name = etLastName.getText().toString();
                user.password = etNewPassword.getText().toString();
                user.role = "nurse";
                user.email = etEmail.getText().toString();
                user.phoneNumber = etPhoneNumber.getText().toString();

                viewModel.insert(user);
                viewModel.getAllUsers();

                tvSuccess.setVisibility(view.VISIBLE);

                etFirstName.setText("");
                etLastName.setText("");
                etEmail.setText("");
                etPhoneNumber.setText("");
                etNewPassword.setText("");
                etNewConfirmPassword.setText("");

            } else {
                tvError.setVisibility(view.VISIBLE);
                etNewPassword.setText("");
                etNewConfirmPassword.setText("");
            }
        });

        // Inflate the layout for this fragment
        return view;
    }
}