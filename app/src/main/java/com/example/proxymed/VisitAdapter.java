package com.example.proxymed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proxymed.data.entity.Visit;

import java.util.List;

public class VisitAdapter extends RecyclerView.Adapter<VisitAdapter.VH> {

    public interface OnLongClick {
        void onLongClick(int position);
    }

    private List<Visit> data;
    private final OnLongClick longClick;

    public VisitAdapter(List<Visit> data, OnLongClick longClick) {
        this.data = data;
        this.longClick = longClick;
    }

    public void setData(List<Visit> newData) {
        this.data = newData;
        notifyDataSetChanged();
    }

    public Visit getItem(int position) {
        return data.get(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_visit, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Visit visit = data.get(position);

        String patient = safe(visit.getPatientName());
        String date = safe(visit.getDate());
        holder.tvHeader.setText(patient + " - " + date);

        //  Constantes vitales
        String vitals =
                "PA: " + n(visit.getPression()) +
                        " | Glycémie: " + f(visit.getGlycemia()) +
                        " | Poids: " + f(visit.getWeight()) + " kg" +
                        " | FR: " + n(visit.getRespRate()) +
                        " | FC: " + n(visit.getHeartRate()) +
                        " | SpO2: " + n(visit.getSpo2()) + "%";

        holder.tvVitals.setText(vitals);
        holder.tvGeneralState.setText("État général: " + safe(visit.getGeneralState()));
        holder.tvExtraNotes.setText("Notes: " + safe(visit.getExtraNotes()));

        // Photo
        boolean hasPhoto = visit.getPhotoUri() != null && !visit.getPhotoUri().trim().isEmpty();
        holder.tvPhoto.setText(hasPhoto ? "Photo: Oui" : "Photo: Non");

        // dresse sauvegardée en BD
        holder.tvAddress.setText("Adresse: " + safe(visit.getAddress()));

        // Appui long = supprimer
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

    private String n(Integer v) {
        return (v == null) ? "—" : String.valueOf(v);
    }

    private String f(Float v) {
        return (v == null) ? "—" : String.valueOf(v);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvHeader, tvVitals, tvGeneralState, tvExtraNotes, tvPhoto, tvAddress;

        VH(@NonNull View itemView) {
            super(itemView);
            tvHeader = itemView.findViewById(R.id.tvHeader);
            tvVitals = itemView.findViewById(R.id.tvVitals);
            tvGeneralState = itemView.findViewById(R.id.tvGeneralState);
            tvExtraNotes = itemView.findViewById(R.id.tvExtraNotes);
            tvPhoto = itemView.findViewById(R.id.tvPhoto);
            tvAddress = itemView.findViewById(R.id.tvAddress);
        }
    }
}