package com.example.proxymed.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proxymed.R;
import com.example.proxymed.data.entity.Visit;

import java.util.List;

public class DoctorVisitAdapter extends RecyclerView.Adapter<DoctorVisitAdapter.VH> {

    public interface OnClick {
        void onClick(int position);
    }

    private List<Visit> data;
    private final OnClick click;

    public DoctorVisitAdapter(List<Visit> data, OnClick click) {
        this.data = data;
        this.click = click;
    }

    public Visit getItem(int position) {
        return data.get(position);
    }

    public void setData(List<Visit> newData) {
        data = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_doctor_visit, parent, false);

        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {

        Visit visit = data.get(position);

        String patient = safe(visit.getPatientName());
        String date = safe(visit.getDate());

        holder.tvHeader.setText(patient + " - " + date);

        String vitals =
                "PA: " + n(visit.getPression()) +
                        " | Gly: " + f(visit.getGlycemia()) +
                        " | Poids: " + f(visit.getWeight()) +
                        " | FC: " + n(visit.getHeartRate());

        holder.tvVitals.setText(vitals);

        holder.itemView.setOnClickListener(v -> {
            if (click != null) click.onClick(position);
        });
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    private String safe(String s) {
        return (s == null || s.trim().isEmpty()) ? "—" : s.trim();
    }

    private String n(Integer v) {
        return (v == null) ? "—" : String.valueOf(v);
    }

    private String f(Float v) {
        return (v == null) ? "—" : String.valueOf(v);
    }

    static class VH extends RecyclerView.ViewHolder {

        TextView tvHeader;
        TextView tvVitals;

        VH(@NonNull View itemView) {
            super(itemView);

            tvHeader = itemView.findViewById(R.id.tvHeader);
            tvVitals = itemView.findViewById(R.id.tvVitals);
        }
    }
}