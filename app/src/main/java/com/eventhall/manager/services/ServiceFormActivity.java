package com.eventhall.manager.services;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.eventhall.manager.R;
import com.eventhall.manager.database.DatabaseHelper;
import com.eventhall.manager.model.Service;

public class ServiceFormActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private EditText etNom, etCategorie, etDescription, etPrix;
    private CheckBox cbDisponible;

    // -1 = mode ajout ; sinon = id du service à modifier
    private int serviceId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_form);

        db = new DatabaseHelper(this);

        TextView tvTitre = findViewById(R.id.tvTitreFormulaire);
        etNom = findViewById(R.id.etNom);
        etCategorie = findViewById(R.id.etCategorie);
        etDescription = findViewById(R.id.etDescription);
        etPrix = findViewById(R.id.etPrix);
        cbDisponible = findViewById(R.id.cbDisponible);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);
        Button btnAnnuler = findViewById(R.id.btnAnnuler);

        // Mode modification : on préremplit les champs
        serviceId = getIntent().getIntExtra("id", -1);
        if (serviceId != -1) {
            tvTitre.setText("Modifier un service");
            etNom.setText(getIntent().getStringExtra("nom"));
            etCategorie.setText(getIntent().getStringExtra("categorie"));
            etDescription.setText(getIntent().getStringExtra("description"));
            etPrix.setText(String.valueOf(getIntent().getDoubleExtra("prix", 0)));
            cbDisponible.setChecked(getIntent().getBooleanExtra("disponible", true));
        }

        btnEnregistrer.setOnClickListener(v -> enregistrer());
        btnAnnuler.setOnClickListener(v -> finish());
    }

    private void enregistrer() {
        String nom = etNom.getText().toString().trim();
        String categorie = etCategorie.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String prixTexte = etPrix.getText().toString().trim();
        boolean disponible = cbDisponible.isChecked();

        // Vérifications
        if (nom.isEmpty()) {
            etNom.setError("Le nom est obligatoire");
            return;
        }
        if (categorie.isEmpty()) {
            etCategorie.setError("La catégorie est obligatoire");
            return;
        }
        if (prixTexte.isEmpty()) {
            etPrix.setError("Le prix est obligatoire");
            return;
        }

        double prix;
        try {
            prix = Double.parseDouble(prixTexte);
        } catch (NumberFormatException e) {
            etPrix.setError("Prix invalide");
            return;
        }

        boolean ok;
        if (serviceId == -1) {
            ok = db.ajouterService(new Service(0, nom, categorie, description, prix, disponible));
        } else {
            ok = db.modifierService(new Service(serviceId, nom, categorie, description, prix, disponible));
        }

        if (ok) {
            Toast.makeText(this, serviceId == -1 ? "Service ajouté" : "Service modifié",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur d'enregistrement", Toast.LENGTH_SHORT).show();
        }
    }
}
