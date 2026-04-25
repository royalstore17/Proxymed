package com.example.proxymed.ui;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.R;
import com.example.proxymed.fcm.NotificationHelper;
import com.example.proxymed.data.entity.Patient;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.databinding.VisitFormBinding;
import com.example.proxymed.viewmodel.PatientListViewModel;
import com.example.proxymed.viewmodel.VisitFormViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class VisitForm extends AppCompatActivity {

    public static final String EXTRA_VISIT_ID = "VISIT_ID";

    private static final int REQ_LOCATION = 1001;

    private VisitFormBinding binding;
    private VisitFormViewModel viewModel;
    private PatientListViewModel patientViewModel;
    private final List<Patient> patientList = new ArrayList<>();

    private int editVisitId = -1;   // -1 = création, >0 = édition
    private Visit existingVisit = null;

    private String selectedPhotoUri = null;
    private ActivityResultLauncher<String> pickImageLauncher;

    private FusedLocationProviderClient fusedClient;
    private final CancellationTokenSource cancellationSource = new CancellationTokenSource();
    private Double currentLat = null;
    private Double currentLng = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.visit_form);
        viewModel = new ViewModelProvider(this).get(VisitFormViewModel.class);
        patientViewModel = new ViewModelProvider(this).get(PatientListViewModel.class);

        editVisitId = getIntent().getIntExtra(EXTRA_VISIT_ID, -1);

        patientViewModel.getPatients().observe(this, patients -> {
            patientList.clear();
            if (patients != null) patientList.addAll(patients);
        });
        patientViewModel.loadPatients();

        binding.etPatientName.setOnClickListener(v -> showPatientPicker());

        // Observation du résultat save/update
        viewModel.getSaveResult().observe(this, ok -> {
            if (ok == null) return;
            viewModel.clearSaveResult();
            String patientName = binding.etPatientName.getText().toString().trim();
            if (editVisitId > 0) {
                NotificationHelper.showVisitUpdatedNotification(this, patientName);
                Toast.makeText(this, "Visite mise à jour", Toast.LENGTH_SHORT).show();
            } else {
                NotificationHelper.showNewVisitNotification(this, patientName);
                Toast.makeText(this, "Visite enregistrée", Toast.LENGTH_SHORT).show();
            }
            finish();
        });

        // Mode édition : charger la visite existante et pré-remplir
        if (editVisitId > 0) {
            viewModel.getVisitToEdit().observe(this, visit -> {
                if (visit == null) return;
                existingVisit = visit;
                prefillForm(visit);
            });
            viewModel.loadVisit(editVisitId);
        }

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedPhotoUri = uri.toString();
                        binding.imgPreview.setVisibility(View.VISIBLE);
                        binding.imgPreview.setImageURI(uri);
                        Toast.makeText(this, "Photo ajoutée", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        binding.btnAddPhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        ensureLocationPermissionAndFetch();

        binding.btnSaveVisit.setOnClickListener(v -> save());
        binding.btnCancel.setOnClickListener(v -> finish());
        binding.etDate.setOnClickListener(v -> openDatePickerForVisit());
    }

    private void prefillForm(Visit visit) {
        binding.etPatientName.setText(visit.getPatientName());
        binding.etDate.setText(visit.getDate());

        if (visit.getPression() != null)  binding.pression.setText(String.valueOf(visit.getPression()));
        if (visit.getGlycemia() != null)  binding.etGlycemia.setText(String.valueOf(visit.getGlycemia()));
        if (visit.getWeight() != null)    binding.etWeight.setText(String.valueOf(visit.getWeight()));
        if (visit.getRespRate() != null)  binding.etRespRate.setText(String.valueOf(visit.getRespRate()));
        if (visit.getHeartRate() != null) binding.etHeartRate.setText(String.valueOf(visit.getHeartRate()));
        if (visit.getSpo2() != null)      binding.etSpo2.setText(String.valueOf(visit.getSpo2()));

        binding.etGeneralState.setText(visit.getGeneralState() != null ? visit.getGeneralState() : "");
        binding.etExtraNotes.setText(visit.getExtraNotes() != null ? visit.getExtraNotes() : "");

        if (visit.getPhotoUri() != null && !visit.getPhotoUri().isEmpty()) {
            selectedPhotoUri = visit.getPhotoUri();
            binding.imgPreview.setVisibility(View.VISIBLE);
            binding.imgPreview.setImageURI(android.net.Uri.parse(selectedPhotoUri));
        }

        if (visit.getLatitude() != null && visit.getLongitude() != null) {
            currentLat = visit.getLatitude();
            currentLng = visit.getLongitude();
        }
    }

    private void showPatientPicker() {
        if (patientList.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Aucun patient")
                    .setMessage("Aucun patient enregistré. Veuillez d'abord créer un patient.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        String[] names = new String[patientList.size()];
        for (int i = 0; i < patientList.size(); i++) {
            Patient p = patientList.get(i);
            names[i] = p.getPrenom() + " " + p.getNom();
        }

        new AlertDialog.Builder(this)
                .setTitle("Sélectionner un patient")
                .setItems(names, (dialog, which) -> {
                    Patient selected = patientList.get(which);
                    binding.etPatientName.setText(selected.getPrenom() + " " + selected.getNom());
                    binding.etPatientName.setError(null);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void openDatePickerForVisit() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    String date = String.format(Locale.getDefault(), "%02d/%02d/%04d", d, (m + 1), y);
                    binding.etDate.setText(date);
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void ensureLocationPermissionAndFetch() {
        boolean fineGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQ_LOCATION
            );
        } else {
            fetchLastLocation();
        }
    }

    private void fetchLastLocation() {
        try {
            fusedClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            currentLat = location.getLatitude();
                            currentLng = location.getLongitude();
                        } else {
                            // getLastLocation() renvoie null si le cache GPS est vide → demande active
                            requestFreshLocation();
                        }
                    })
                    .addOnFailureListener(e -> requestFreshLocation());
        } catch (SecurityException e) {
            currentLat = null;
            currentLng = null;
        }
    }

    @SuppressWarnings("MissingPermission")
    private void requestFreshLocation() {
        try {
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                            cancellationSource.getToken())
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            currentLat = location.getLatitude();
                            currentLng = location.getLongitude();
                        }
                    });
        } catch (SecurityException ignored) {}
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancellationSource.cancel();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            boolean granted = false;
            for (int r : grantResults) {
                if (r == PackageManager.PERMISSION_GRANTED) { granted = true; break; }
            }
            if (granted) {
                fetchLastLocation();
            } else {
                Toast.makeText(this,
                        "Permission localisation refusée. Visite enregistrée sans position.",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String reverseGeocode(Double lat, Double lng) {
        if (lat == null || lng == null) return null;
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (addresses != null && !addresses.isEmpty()) {
                return addresses.get(0).getAddressLine(0);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void save() {
        if (!validate()) return;

        Visit visit = (editVisitId > 0 && existingVisit != null) ? existingVisit : new Visit();
        visit.setPatientName(binding.etPatientName.getText().toString().trim());
        visit.setDate(binding.etDate.getText().toString().trim());
        visit.setPression(parseIntOrNull(binding.pression.getText().toString()));
        visit.setGlycemia(parseFloatOrNull(binding.etGlycemia.getText().toString()));
        visit.setWeight(parseFloatOrNull(binding.etWeight.getText().toString()));
        visit.setRespRate(parseIntOrNull(binding.etRespRate.getText().toString()));
        visit.setHeartRate(parseIntOrNull(binding.etHeartRate.getText().toString()));
        visit.setSpo2(parseIntOrNull(binding.etSpo2.getText().toString()));
        visit.setGeneralState(binding.etGeneralState.getText().toString().trim());
        visit.setExtraNotes(binding.etExtraNotes.getText().toString().trim());
        visit.setPhotoUri(selectedPhotoUri);
        visit.setLatitude(currentLat);
        visit.setLongitude(currentLng);
        visit.setAddress(reverseGeocode(currentLat, currentLng));

        SharedPreferences prefs = androidx.preference.PreferenceManager
                .getDefaultSharedPreferences(this);
        int nurseId = prefs.getInt("CONNECTED_NURSE_ID", 1);
        visit.setNurseId(nurseId);

        if (editVisitId > 0 && existingVisit != null) {
            viewModel.updateVisit(visit);
        } else {
            viewModel.saveVisit(visit);
        }
    }

    private boolean validate() {
        boolean valid = true;

        // Nom du patient — obligatoire
        String patient = binding.etPatientName.getText().toString().trim();
        if (patient.isEmpty()) {
            binding.etPatientName.setError("Champ obligatoire");
            valid = false;
        } else {
            binding.etPatientName.setError(null);
        }

        // Date — obligatoire
        if (binding.etDate.getText().toString().trim().isEmpty()) {
            binding.etDate.setError("Veuillez sélectionner une date");
            valid = false;
        } else {
            binding.etDate.setError(null);
        }

        // Pression artérielle — obligatoire, nombre entier
        if (parseIntOrNull(binding.pression.getText().toString()) == null) {
            binding.pression.setError("Entrez un nombre entier");
            valid = false;
        } else {
            binding.pression.setError(null);
        }

        // Glycémie — obligatoire, nombre décimal
        if (parseFloatOrNull(binding.etGlycemia.getText().toString()) == null) {
            binding.etGlycemia.setError("Entrez un nombre");
            valid = false;
        } else {
            binding.etGlycemia.setError(null);
        }

        // Poids — obligatoire, nombre décimal
        if (parseFloatOrNull(binding.etWeight.getText().toString()) == null) {
            binding.etWeight.setError("Entrez un nombre");
            valid = false;
        } else {
            binding.etWeight.setError(null);
        }

        // Fréquence respiratoire — obligatoire, nombre entier
        if (parseIntOrNull(binding.etRespRate.getText().toString()) == null) {
            binding.etRespRate.setError("Entrez un nombre entier");
            valid = false;
        } else {
            binding.etRespRate.setError(null);
        }

        // Fréquence cardiaque — obligatoire, nombre entier
        if (parseIntOrNull(binding.etHeartRate.getText().toString()) == null) {
            binding.etHeartRate.setError("Entrez un nombre entier");
            valid = false;
        } else {
            binding.etHeartRate.setError(null);
        }

        // SpO2 — obligatoire, nombre entier
        if (parseIntOrNull(binding.etSpo2.getText().toString()) == null) {
            binding.etSpo2.setError("Entrez un nombre entier");
            valid = false;
        } else {
            binding.etSpo2.setError(null);
        }

        return valid;
    }

    private Integer parseIntOrNull(String s) {
        try {
            s = s.trim();
            return s.isEmpty() ? null : Integer.parseInt(s);
        } catch (Exception e) { return null; }
    }

    private Float parseFloatOrNull(String s) {
        try {
            s = s.trim();
            return s.isEmpty() ? null : Float.parseFloat(s);
        } catch (Exception e) { return null; }
    }
}