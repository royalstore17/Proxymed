package com.example.proxymed.ui.fragmentDoctor;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.databinding.FragmentDoctorVisitDetailBinding;
import com.example.proxymed.viewmodel.DoctorViewModel;

public class DoctorVisitDetail extends Fragment {

    private static final String ARG_VISIT_ID = "visit_id";

    private FragmentDoctorVisitDetailBinding binding;
    private DoctorViewModel viewModel;

    private int visitId = -1;
    private Visit currentVisit;

    public DoctorVisitDetail() {}

    public static DoctorVisitDetail newInstance(int visitId) {
        DoctorVisitDetail f = new DoctorVisitDetail();
        Bundle b = new Bundle();
        b.putInt(ARG_VISIT_ID, visitId);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentDoctorVisitDetailBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(DoctorViewModel.class);

        if (getArguments() != null) {
            visitId = getArguments().getInt(ARG_VISIT_ID, -1);
        }

        if (visitId <= 0) {
            Toast.makeText(requireContext(), "Visite invalide.", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
            return binding.getRoot();
        }

        viewModel.getVisitDetail().observe(getViewLifecycleOwner(), this::displayVisit);

        viewModel.getNoteSaved().observe(getViewLifecycleOwner(), ok -> {
            if (ok == null || !isAdded() || binding == null) return;
            viewModel.clearNoteSaved();
            if (ok) {
                Toast.makeText(requireContext(), "Note enregistrée.", Toast.LENGTH_SHORT).show();
                viewModel.loadVisitById(visitId);
            } else {
                Toast.makeText(requireContext(), "Erreur lors de l'enregistrement.", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getVisitArchived().observe(getViewLifecycleOwner(), ok -> {
            if (ok == null || !isAdded() || binding == null) return;
            viewModel.clearVisitArchived();
            if (ok) {
                Toast.makeText(requireContext(), "Visite archivée.", Toast.LENGTH_SHORT).show();
                viewModel.loadVisitById(visitId);
            } else {
                Toast.makeText(requireContext(), "Erreur lors de l'archivage.", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnSaveNote.setOnClickListener(v -> {
            if (currentVisit == null) return;
            viewModel.saveDoctorNote(visitId, binding.etDoctorNote.getText().toString().trim());
        });
        binding.btnArchive.setOnClickListener(v -> {
            if (currentVisit == null) return;
            viewModel.archiveVisit(visitId);
        });
        binding.btnMap.setOnClickListener(v -> openMap());
        binding.btnBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        viewModel.loadVisitById(visitId);
        return binding.getRoot();
    }

    private void displayVisit(Visit visit) {
        if (!isAdded() || binding == null) return;
        currentVisit = visit;

        if (visit == null) {
            Toast.makeText(requireContext(), "Visite introuvable.", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
            return;
        }

        binding.tvInfos.setText("Patient: " + s(visit.getPatientName()) + " | Date: " + s(visit.getDate()));

        String vitals =
                "PA: " + n(visit.getPression()) +
                " | Glycémie: " + f(visit.getGlycemia()) +
                " | Poids: " + f(visit.getWeight()) + " kg" +
                " | FR: " + n(visit.getRespRate()) +
                " | FC: " + n(visit.getHeartRate()) +
                " | SpO2: " + n(visit.getSpo2()) + "%";
        binding.tvVitals.setText(vitals);

        binding.tvNotesNurse.setText("État général: " + s(visit.getGeneralState()) + "\nNotes: " + s(visit.getExtraNotes()));
        binding.etDoctorNote.setText(visit.getDoctorNote());

        if (visit.isArchived()) {
            binding.btnArchive.setEnabled(false);
            binding.btnArchive.setText("Déjà archivée");
        }
    }

    private void openMap() {
        if (currentVisit == null) return;
        Double lat = currentVisit.getLatitude();
        Double lng = currentVisit.getLongitude();
        if (lat == null || lng == null) {
            Toast.makeText(requireContext(), "Localisation non disponible.", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = Uri.parse("geo:" + lat + "," + lng + "?q=" + lat + "," + lng + "(Visite)");
        startActivity(new Intent(Intent.ACTION_VIEW, uri));
    }

    private String s(String v) { return (v == null || v.trim().isEmpty()) ? "—" : v.trim(); }
    private String n(Integer v) { return (v == null) ? "—" : String.valueOf(v); }
    private String f(Float v) { return (v == null) ? "—" : String.valueOf(v); }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}