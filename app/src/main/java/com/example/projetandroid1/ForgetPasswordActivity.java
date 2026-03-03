package com.example.projetandroid1;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.projetandroid1.data.UserViewModel;
import com.example.projetandroid1.databinding.ActivityForgetPasswordBinding;

public class ForgetPasswordActivity extends AppCompatActivity {

    private ActivityForgetPasswordBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityForgetPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        UserViewModel viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        binding.btChangePassword.setOnClickListener(v -> {
            String oldPassword = binding.etResetOldPassword.getText().toString();
            String newPassword = binding.etResetNewPassword.getText().toString();
            String confirmNewPassword = binding.etResetNewConfirmPassword.getText().toString();
            String email = binding.etResetEmail.getText().toString();
            TextView error = binding.tvError;
            TextView tvSuccess = binding.tvSuccess;

            if(!newPassword.equals(confirmNewPassword)) {
                error.setVisibility(View.VISIBLE);
                return;
            }

            viewModel.changePassword(email, oldPassword, newPassword, success -> {
                runOnUiThread(() -> {
                    if (success) {
                        tvSuccess.setVisibility(View.VISIBLE);
                    } else {
                        error.setVisibility(View.VISIBLE);
                    }
                });
            });

        });

        binding.btGoBackLogin.setOnClickListener(v -> {
            finish();
        });
    }
}