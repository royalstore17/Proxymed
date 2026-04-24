package com.example.proxymed.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.example.proxymed.R;
import com.example.proxymed.databinding.NursePageBinding;
import com.example.proxymed.ui.fragmentNurse.PatientList;
import com.example.proxymed.ui.fragmentNurse.Profile;
import com.example.proxymed.ui.fragmentNurse.VisitList;


public class NursePage extends AppCompatActivity {

    private NursePageBinding binder;

    private final ActivityResultLauncher<String> notifPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestNotificationPermission();

        binder = DataBindingUtil.setContentView(this, R.layout.nurse_page);

        if (savedInstanceState == null) {
            switchFragment(new VisitList());
            binder.bottomNav.setSelectedItemId(R.id.nav_visits);
        }

        binder.bottomNav.setOnItemSelectedListener(item -> {

            Fragment fragment;

            int id = item.getItemId();

            if (id == R.id.nav_visits) {
                fragment = new VisitList();
            } else if (id == R.id.nav_patients) {
                fragment = new PatientList();
            } else {
                fragment = new Profile();
            }

            switchFragment(fragment);
            return true;
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void switchFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.nurse_fragment_container, fragment)
                .commit();
    }
}