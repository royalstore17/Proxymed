package com.example.proxymed.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.R;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.databinding.VisitFormBinding;
import com.example.proxymed.viewmodel.VisitFormViewModel;

public class VisitForm extends AppCompatActivity {

    private VisitFormBinding binding;
    private VisitFormViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.visit_form);
        viewModel = new ViewModelProvider(this).get(VisitFormViewModel.class);

        binding.btnSaveVisit.setOnClickListener(v -> save());
        binding.btnCancel.setOnClickListener(v -> finish());
    }

    private void save() {

        String patient = binding.etPatientName.getText().toString().trim();
        String date = binding.etDate.getText().toString().trim();

        if (patient.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Nom du patient et date obligatoires.", Toast.LENGTH_SHORT).show();
            return;
        }

        Visit visit = new Visit();
        visit.setPatientName(patient);
        visit.setDate(date);

        // Constantes vitales
        visit.setSystolic(parseIntOrNull(binding.etSystolic.getText().toString()));
        visit.setDiastolic(parseIntOrNull(binding.etDiastolic.getText().toString()));
        visit.setGlycemia(parseFloatOrNull(binding.etGlycemia.getText().toString()));
        visit.setWeight(parseFloatOrNull(binding.etWeight.getText().toString()));
        visit.setRespRate(parseIntOrNull(binding.etRespRate.getText().toString()));
        visit.setHeartRate(parseIntOrNull(binding.etHeartRate.getText().toString()));
        visit.setSpo2(parseIntOrNull(binding.etSpo2.getText().toString()));

        // Observations
        visit.setGeneralState(binding.etGeneralState.getText().toString().trim());
        visit.setExtraNotes(binding.etExtraNotes.getText().toString().trim());

        viewModel.saveVisit(visit, () -> {
            Toast.makeText(this, "Visite enregistrée", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private Integer parseIntOrNull(String s) {
        try {
            s = s.trim();
            if (s.isEmpty()) return null;
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    private Float parseFloatOrNull(String s) {
        try {
            s = s.trim();
            if (s.isEmpty()) return null;
            return Float.parseFloat(s);
        } catch (Exception e) {
            return null;
        }
    }
}
