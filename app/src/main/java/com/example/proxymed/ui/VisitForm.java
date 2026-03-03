package com.example.proxymed.ui;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.R;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.databinding.VisitFormBinding;
import com.example.proxymed.viewmodel.VisitFormViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class VisitForm extends AppCompatActivity {

    private static final int REQ_LOCATION = 1001;

    private VisitFormBinding binding;
    private VisitFormViewModel viewModel;

    // Photo
    private String selectedPhotoUri = null;
    private ActivityResultLauncher<String> pickImageLauncher;

    // Location
    private FusedLocationProviderClient fusedClient;
    private Double currentLat = null;
    private Double currentLng = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.visit_form);
        viewModel = new ViewModelProvider(this).get(VisitFormViewModel.class);

        // Galerie (photo)
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedPhotoUri = uri.toString();

                        // Preview
                        binding.imgPreview.setVisibility(View.VISIBLE);
                        binding.imgPreview.setImageURI(uri);

                        Toast.makeText(this, "Photo ajoutée ", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        binding.btnAddPhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // Localisation
        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        ensureLocationPermissionAndFetch();

        // Boutons
        binding.btnSaveVisit.setOnClickListener(v -> save());
        binding.btnCancel.setOnClickListener(v -> finish());
        binding.etDate.setOnClickListener(v -> openDatePickerForVisit());
    }
    private void openDatePickerForVisit() {

        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    String date = String.format("%02d/%02d/%04d", d, (m + 1), y);
                    binding.etDate.setText(date);
                },
                year, month, day
        );

        dialog.show();
    }

    // Permissions + position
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
                            currentLat = null;
                            currentLng = null;
                        }
                    })
                    .addOnFailureListener(e -> {
                        currentLat = null;
                        currentLng = null;
                    });
        } catch (SecurityException e) {
            currentLat = null;
            currentLng = null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQ_LOCATION) {
            boolean granted = false;
            for (int r : grantResults) {
                if (r == PackageManager.PERMISSION_GRANTED) {
                    granted = true;
                    break;
                }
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
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception ignored) {}

        return null;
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

        // Photo (peut être null)
        visit.setPhotoUri(selectedPhotoUri);

        // Position (peut être null)
        visit.setLatitude(currentLat);
        visit.setLongitude(currentLng);

        // Adresse sauvegardée (peut être null)
        String address = reverseGeocode(currentLat, currentLng);
        visit.setAddress(address);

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