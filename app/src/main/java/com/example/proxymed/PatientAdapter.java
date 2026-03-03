package com.example.proxymed.ui.nurse;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proxymed.R;
import com.example.proxymed.data.entity.Patient;

import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.VH> {

    public interface OnLongClick {
        void onLongClick(int position);
    }

    private List<Patient> data;
    private final OnLongClick longClick;

    public PatientAdapter(List<Patient> data, OnLongClick longClick) {
        this.data = data;
        this.longClick = longClick;
    }

    public Patient getItem(int position) {
        return data.get(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_patient, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Patient p = data.get(position);

        String nom = safe(p.getNom());
        String prenom = safe(p.getPrenom());

        holder.tvName.setText(nom + " " + prenom);
        holder.tvDob.setText("Naissance: " + safe(p.getDateNaissance()));
        holder.tvPhone.setText("Téléphone: " + safe(p.getTelephone()));

        holder.itemView.setOnLongClickListener(v -> {
            if (longClick != null) longClick.onLongClick(position);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    private String safe(String s) {
        return (s == null || s.trim().isEmpty()) ? "—" : s.trim();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvDob, tvPhone;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDob = itemView.findViewById(R.id.tvDob);
            tvPhone = itemView.findViewById(R.id.tvPhone);
        }
    }
}