package com.eventhall.manager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eventhall.manager.R;
import com.eventhall.manager.model.Service;

import java.util.ArrayList;

public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder> {

    // Permet à l'écran de savoir quand on clique sur Modifier ou Supprimer
    public interface OnServiceActionListener {
        void onModifier(Service service);
        void onSupprimer(Service service);
    }

    private ArrayList<Service> services;
    private final OnServiceActionListener listener;

    public ServiceAdapter(ArrayList<Service> services, OnServiceActionListener listener) {
        this.services = services;
        this.listener = listener;
    }

    // Remplace la liste affichée (utile après recherche, filtre, ajout...)
    public void setServices(ArrayList<Service> nouvelleListe) {
        this.services = nouvelleListe;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = services.get(position);

        holder.tvNom.setText(service.getNom());
        holder.tvCategorie.setText("Catégorie : " + service.getCategorie());
        holder.tvDescription.setText(service.getDescription());
        holder.tvPrix.setText(service.getPrix() + " DA");
        holder.tvDisponible.setText(service.isDisponible() ? "Disponible" : "Non disponible");

        holder.btnModifier.setOnClickListener(v -> listener.onModifier(service));
        holder.btnSupprimer.setOnClickListener(v -> listener.onSupprimer(service));
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    static class ServiceViewHolder extends RecyclerView.ViewHolder {
        TextView tvNom, tvCategorie, tvDescription, tvPrix, tvDisponible;
        Button btnModifier, btnSupprimer;

        ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tvNom);
            tvCategorie = itemView.findViewById(R.id.tvCategorie);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvPrix = itemView.findViewById(R.id.tvPrix);
            tvDisponible = itemView.findViewById(R.id.tvDisponible);
            btnModifier = itemView.findViewById(R.id.btnModifier);
            btnSupprimer = itemView.findViewById(R.id.btnSupprimer);
        }
    }
}