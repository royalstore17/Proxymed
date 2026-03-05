package com.example.proxymed.ui.fragmentDoctor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.proxymed.R;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.databinding.FragmentDoctorVisitListBinding;
import com.example.proxymed.DoctorVisitAdapter;
import com.example.proxymed.viewmodel.DoctorViewModel;

import java.util.ArrayList;
import java.util.List;

public class DoctorVisitListFragment extends Fragment {

    private FragmentDoctorVisitListBinding binding;
    private DoctorViewModel viewModel;

    private final List<Visit> visits = new ArrayList<>();
    private DoctorVisitAdapter adapter;

    public DoctorVisitListFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentDoctorVisitListBinding.inflate(inflater, container, false);

        viewModel = new ViewModelProvider(this).get(DoctorViewModel.class);

        binding.rvVisits.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new DoctorVisitAdapter(visits, position -> {
            Visit v = adapter.getItem(position);

            // ✅ ouvre le fragment détail (à créer après)
            DoctorVisitDetailFragment frag = DoctorVisitDetailFragment.newInstance(v.getId());

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.doctorContainer, frag)
                    .addToBackStack(null)
                    .commit();
        });

        binding.rvVisits.setAdapter(adapter);

        reload();
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        viewModel.getAllVisits(result -> {

            if (!isAdded() || binding == null) return;

            visits.clear();
            if (result != null) visits.addAll(result);

            adapter.notifyDataSetChanged();
            updateEmptyState(visits.isEmpty());
        });
    }

    private void updateEmptyState(boolean isEmpty) {
        if (binding == null) return;

        binding.tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvVisits.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}