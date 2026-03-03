package com.example.proxymed.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
    private String selectedPhotoUri = null;

    // Launcher pour choisir une image dans la galerie
    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.visit_form);
        viewModel = new ViewModelProvider(this).get(VisitFormViewModel.class);

        // Initialiser le launcher galerie
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedPhotoUri = uri.toString();

                        binding.imgPreview.setImageURI(uri);
                        binding.imgPreview.setVisibility(android.view.View.VISIBLE);

                        Toast.makeText(this, "Photo ajoutée ", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        binding.btnAddPhoto.setOnClickListener(v -> {
            pickImageLauncher.launch("image/*");
        });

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
        visit.setPression(parseIntOrNull(binding.pression.getText().toString()));
        visit.setGlycemia(parseFloatOrNull(binding.etGlycemia.getText().toString()));
        visit.setWeight(parseFloatOrNull(binding.etWeight.getText().toString()));
        visit.setRespRate(parseIntOrNull(binding.etRespRate.getText().toString()));
        visit.setHeartRate(parseIntOrNull(binding.etHeartRate.getText().toString()));
        visit.setSpo2(parseIntOrNull(binding.etSpo2.getText().toString()));

        // Observations
        visit.setGeneralState(binding.etGeneralState.getText().toString().trim());
        visit.setExtraNotes(binding.etExtraNotes.getText().toString().trim());

        // Sauvegarder l'URI de la photo
        visit.setPhotoUri(selectedPhotoUri);

        viewModel.saveVisit(visit, () -> {
            Toast.makeText(this, "Visite enregistrée ", Toast.LENGTH_SHORT).show();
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