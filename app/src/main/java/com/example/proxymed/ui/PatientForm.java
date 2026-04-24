package com.example.proxymed.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.R;
import com.example.proxymed.data.entity.Patient;
import com.example.proxymed.databinding.PatientFormBinding;
import com.example.proxymed.viewmodel.PatientListViewModel;

import java.util.Calendar;

public class PatientForm extends AppCompatActivity {

    private PatientFormBinding binding;
    private PatientListViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.patient_form);
        viewModel = new ViewModelProvider(this).get(PatientListViewModel.class);

        viewModel.getInsertResult().observe(this, ok -> {
            if (ok == null) return;
            viewModel.clearInsertResult();
            if (ok) {
                Toast.makeText(this, "Patient enregistré", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de l'enregistrement.", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnCancel.setOnClickListener(v -> finish());
        binding.btnSavePatient.setOnClickListener(v -> savePatient());
        binding.etDateNaissance.setOnClickListener(v -> openDatePickerForBirth());
    }

    private void savePatient() {
        String nom = binding.edNom.getText().toString().trim();
        String prenom = binding.edPrenom.getText().toString().trim();
        String dateNaissance = binding.etDateNaissance.getText().toString().trim();
        String telephone = binding.edTelephone.getText().toString().trim();

        if (nom.isEmpty() || prenom.isEmpty() || dateNaissance.isEmpty() || telephone.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs.", Toast.LENGTH_SHORT).show();
            return;
        }

        Patient patient = new Patient();
        patient.setNom(nom);
        patient.setPrenom(prenom);
        patient.setDateNaissance(dateNaissance);
        patient.setTelephone(telephone);

        viewModel.insert(patient);
    }

    private void openDatePickerForBirth() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    String date = String.format("%02d/%02d/%04d", d, (m + 1), y);
                    binding.etDateNaissance.setText(date);
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show();
    }
}