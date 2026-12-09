package com.eventhall.manager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.eventhall.manager.model.Service;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventHall.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_SERVICES = "services";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_SERVICES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT, " +
                "categorie TEXT, " +
                "description TEXT, " +
                "prix REAL, " +
                "disponible INTEGER)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SERVICES);
        onCreate(db);
    }

    // Ajouter un service
    public boolean ajouterService(Service service) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("nom", service.getNom());
        values.put("categorie", service.getCategorie());
        values.put("description", service.getDescription());
        values.put("prix", service.getPrix());
        values.put("disponible", service.isDisponible() ? 1 : 0);

        long resultat = db.insert(TABLE_SERVICES, null, values);

        return resultat != -1;
    }

    // Afficher tous les services
    public ArrayList<Service> afficherServices() {

        ArrayList<Service> liste = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_SERVICES, null
        );

        if (cursor.moveToFirst()) {

            do {
                Service service = new Service(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getDouble(4),
                        cursor.getInt(5) == 1
                );

                liste.add(service);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return liste;
    }

    // Supprimer un service
    public boolean supprimerService(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int resultat = db.delete(
                TABLE_SERVICES,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return resultat > 0;
    }

    // Modifier un service existant
    public boolean modifierService(Service service) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("nom", service.getNom());
        values.put("categorie", service.getCategorie());
        values.put("description", service.getDescription());
        values.put("prix", service.getPrix());
        values.put("disponible", service.isDisponible() ? 1 : 0);

        int resultat = db.update(
                TABLE_SERVICES,
                values,
                "id = ?",
                new String[]{String.valueOf(service.getId())}
        );

        return resultat > 0;
    }

    // Rechercher des services par nom
    public ArrayList<Service> rechercherServices(String texte) {

        ArrayList<Service> liste = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_SERVICES + " WHERE nom LIKE ?",
                new String[]{"%" + texte + "%"}
        );

        if (cursor.moveToFirst()) {

            do {
                Service service = new Service(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getDouble(4),
                        cursor.getInt(5) == 1
                );

                liste.add(service);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return liste;
    }

    // Filtrer les services par catégorie
    public ArrayList<Service> filtrerParCategorie(String categorie) {

        ArrayList<Service> liste = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_SERVICES + " WHERE categorie = ?",
                new String[]{categorie}
        );

        if (cursor.moveToFirst()) {

            do {
                Service service = new Service(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getDouble(4),
                        cursor.getInt(5) == 1
                );

                liste.add(service);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return liste;
    }
}