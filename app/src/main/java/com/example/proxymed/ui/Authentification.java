package com.example.proxymed.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.example.proxymed.R;
import com.example.proxymed.databinding.AuthentificationBinding;
import com.example.proxymed.ui.fragmentConnexion.SignIn;

public class Authentification extends AppCompatActivity {

    private AuthentificationBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.authentification);

        if (savedInstanceState == null) {
            switchFragment(new SignIn(), false);
        }
    }

    public void switchFragment(Fragment fragment, boolean addToBackStack) {
        var transaction = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.authFragmentContainer, fragment);

        if (addToBackStack) {
            transaction.addToBackStack(null);
        }

        transaction.commit();
    }
}