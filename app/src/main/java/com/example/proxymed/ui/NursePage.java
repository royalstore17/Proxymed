package com.example.proxymed.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.example.proxymed.R;
import com.example.proxymed.databinding.NursePageBinding;
import com.example.proxymed.ui.fragmentNurse.PatientList;
import com.example.proxymed.ui.fragmentNurse.Profile;
import com.example.proxymed.ui.fragmentNurse.VisitList;


public class NursePage extends AppCompatActivity {

    private NursePageBinding binder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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

    private void switchFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.nurse_fragment_container, fragment)
                .commit();
    }
}