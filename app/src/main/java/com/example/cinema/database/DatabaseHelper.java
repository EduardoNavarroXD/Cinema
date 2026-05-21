package com.example.cinema.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "cinema.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE filmes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "titulo TEXT NOT NULL," +
                "genero TEXT," +
                "duracao INTEGER)");

        db.execSQL("CREATE TABLE salas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "numero INTEGER," +
                "capacidade INTEGER," +
                "recursos TEXT)");

        db.execSQL("CREATE TABLE sessoes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "filme_id INTEGER," +
                "sala_id INTEGER," +
                "horario TEXT," +
                "data TEXT," +
                "preco_base REAL," +
                "FOREIGN KEY(filme_id) REFERENCES filmes(id)," +
                "FOREIGN KEY(sala_id) REFERENCES salas(id))");

        db.execSQL("CREATE TABLE clientes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nome TEXT NOT NULL," +
                "email TEXT," +
                "telefone TEXT)");

        db.execSQL("CREATE TABLE ingressos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sessao_id INTEGER," +
                "cliente_id INTEGER," +
                "assento TEXT," +
                "valor REAL," +
                "tipo TEXT," +
                "FOREIGN KEY(sessao_id) REFERENCES sessoes(id)," +
                "FOREIGN KEY(cliente_id) REFERENCES clientes(id))");

        db.execSQL("CREATE TABLE cartoes_fidelidade (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "cliente_id INTEGER," +
                "numero TEXT," +
                "pontos INTEGER DEFAULT 0," +
                "FOREIGN KEY(cliente_id) REFERENCES clientes(id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS ingressos");
        db.execSQL("DROP TABLE IF EXISTS sessoes");
        db.execSQL("DROP TABLE IF EXISTS filmes");
        db.execSQL("DROP TABLE IF EXISTS salas");
        db.execSQL("DROP TABLE IF EXISTS clientes");
        db.execSQL("DROP TABLE IF EXISTS cartoes_fidelidade");
        onCreate(db);
    }
}