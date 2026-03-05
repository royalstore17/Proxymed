package com.example.proxymed.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.proxymed.R;
import com.example.proxymed.databinding.DoctorPageBinding;
import com.example.proxymed.ui.fragmentDoctor.DoctorProfile;
import com.example.proxymed.ui.fragmentDoctor.DoctorVisitList;
import com.example.proxymed.ui.fragmentConnexion.DoctorSession;

public class DoctorPage extends AppCompatActivity {

    private DoctorPageBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (DoctorSession.get(this) == -1) {
            startActivity(new Intent(this, Authentification.class));
            finish();
            return;
        }

        binding = DataBindingUtil.setContentView(this, R.layout.doctor_page);

        // Par défaut : Visites
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.doctorContainer, new DoctorVisitList())
                    .commit();
        }

        binding.bottomDoctorNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.navDoctorVisits) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.doctorContainer, new DoctorVisitList())
                        .commit();
                return true;
            }

            if (item.getItemId() == R.id.navDoctorProfile) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.doctorContainer, new DoctorProfile())
                        .commit();
                return true;
            }

            return false;
        });
    }
}