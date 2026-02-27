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
import com.example.projetandroid1.databinding.FragmentRegisterBinding;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentRegisterBinding.inflate(inflater, container, false);

        UserViewModel viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        binding.btRegister.setOnClickListener(v -> { //au clic on enregistre
            binding.tvSuccess.setVisibility(View.GONE);
            binding.tvError.setVisibility(View.GONE);

            String password = binding.etNewPassword.getText().toString();
            String confirmPassword = binding.etNewConfirmPassword.getText().toString();

            if(password.equals(confirmPassword)) {
                User user = new User();
                user.first_name = binding.etNewFirstName.getText().toString();
                user.last_name = binding.etNewLastName.getText().toString();
                user.password = binding.etNewPassword.getText().toString();
                user.role = "nurse";
                user.email = binding.etEmail.getText().toString();
                user.phoneNumber = binding.etPhoneNumber.getText().toString();

                viewModel.insert(user);
                viewModel.getAllUsers();

                binding.tvSuccess.setVisibility(View.VISIBLE);

                binding.etNewFirstName.setText("");
                binding.etNewLastName.setText("");
                binding.etEmail.setText("");
                binding.etPhoneNumber.setText("");
                binding.etNewPassword.setText("");
                binding.etNewConfirmPassword.setText("");

            } else {
                binding.tvError.setVisibility(View.VISIBLE);
                binding.etNewPassword.setText("");
                binding.etNewConfirmPassword.setText("");
            }
        });

        // Inflate the layout for this fragment
        return binding.getRoot();
    }
}