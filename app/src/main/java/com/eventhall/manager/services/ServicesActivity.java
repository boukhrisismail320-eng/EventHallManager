package com.eventhall.manager.services;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eventhall.manager.R;
import com.eventhall.manager.adapter.ServiceAdapter;
import com.eventhall.manager.database.DatabaseHelper;
import com.eventhall.manager.model.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;

public class ServicesActivity extends AppCompatActivity {

    private static final String TOUTES = "Toutes les catégories";

    private DatabaseHelper db;
    private ServiceAdapter adapter;
    private EditText etRecherche;
    private Spinner spinnerFiltre;
    private boolean spinnerPret = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services);

        db = new DatabaseHelper(this);

        etRecherche = findViewById(R.id.etRecherche);
        spinnerFiltre = findViewById(R.id.spinnerFiltre);
        RecyclerView recycler = findViewById(R.id.recyclerServices);
        Button btnAjouter = findViewById(R.id.btnAjouter);

        // Liste
        adapter = new ServiceAdapter(new ArrayList<>(), new ServiceAdapter.OnServiceActionListener() {
            @Override
            public void onModifier(Service service) {
                Intent intent = new Intent(ServicesActivity.this, ServiceFormActivity.class);
                intent.putExtra("id", service.getId());
                intent.putExtra("nom", service.getNom());
                intent.putExtra("categorie", service.getCategorie());
                intent.putExtra("description", service.getDescription());
                intent.putExtra("prix", service.getPrix());
                intent.putExtra("disponible", service.isDisponible());
                startActivity(intent);
            }

            @Override
            public void onSupprimer(Service service) {
                confirmerSuppression(service);
            }
        });
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        // Bouton Ajouter
        btnAjouter.setOnClickListener(v ->
                startActivity(new Intent(ServicesActivity.this, ServiceFormActivity.class)));

        // Recherche pendant la saisie
        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                appliquerRechercheEtFiltre();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Filtre par catégorie
        spinnerFiltre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (spinnerPret) {
                    appliquerRechercheEtFiltre();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    // On recharge les données chaque fois qu'on revient sur cet écran
    @Override
    protected void onResume() {
        super.onResume();
        remplirSpinner();
        appliquerRechercheEtFiltre();
    }

    // Remplit le menu déroulant avec les catégories existantes
    private void remplirSpinner() {
        String selectionActuelle = spinnerPret && spinnerFiltre.getSelectedItem() != null
                ? spinnerFiltre.getSelectedItem().toString() : TOUTES;

        LinkedHashSet<String> categories = new LinkedHashSet<>();
        categories.add(TOUTES);
        for (Service s : db.afficherServices()) {
            if (s.getCategorie() != null && !s.getCategorie().trim().isEmpty()) {
                categories.add(s.getCategorie().trim());
            }
        }

        ArrayList<String> liste = new ArrayList<>(categories);
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, liste);

        spinnerPret = false;
        spinnerFiltre.setAdapter(spinnerAdapter);
        int position = liste.indexOf(selectionActuelle);
        spinnerFiltre.setSelection(position >= 0 ? position : 0);
        spinnerPret = true;
    }

    // Combine le texte de recherche et la catégorie choisie
    private void appliquerRechercheEtFiltre() {
        String texte = etRecherche.getText().toString().trim();
        String categorie = spinnerFiltre.getSelectedItem() != null
                ? spinnerFiltre.getSelectedItem().toString() : TOUTES;

        ArrayList<Service> resultat;
        if (!texte.isEmpty()) {
            resultat = new ArrayList<>();
            for (Service s : db.rechercherServices(texte)) {
                if (categorie.equals(TOUTES) || categorie.equals(s.getCategorie())) {
                    resultat.add(s);
                }
            }
        } else if (!categorie.equals(TOUTES)) {
            resultat = db.filtrerParCategorie(categorie);
        } else {
            resultat = db.afficherServices();
        }

        adapter.setServices(resultat);
    }

    // Demande confirmation avant de supprimer
    private void confirmerSuppression(Service service) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer")
                .setMessage("Supprimer le service « " + service.getNom() + " » ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    if (db.supprimerService(service.getId())) {
                        Toast.makeText(this, "Service supprimé", Toast.LENGTH_SHORT).show();
                        remplirSpinner();
                        appliquerRechercheEtFiltre();
                    } else {
                        Toast.makeText(this, "Erreur de suppression", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Non", null)
                .show();
    }
}