package com.example.cinema.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.cinema.model.Filme;
import java.util.ArrayList;
import java.util.List;

public class FilmeDAO {
    private final DatabaseHelper helper;

    public FilmeDAO(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long inserir(Filme filme) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("titulo", filme.getTitulo());
        cv.put("genero", filme.getGenero());
        cv.put("duracao", filme.getDuracaoMinutos());
        long id = db.insert("filmes", null, cv);
        db.close();
        return id;
    }

    public List<Filme> listarTodos() {
        List<Filme> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM filmes ORDER BY titulo", null);
        while (cursor.moveToNext()) {
            Filme f = new Filme();
            f.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            f.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow("titulo")));
            f.setGenero(cursor.getString(cursor.getColumnIndexOrThrow("genero")));
            f.setDuracaoMinutos(cursor.getInt(cursor.getColumnIndexOrThrow("duracao")));
            lista.add(f);
        }
        cursor.close();
        db.close();
        return lista;
    }

    public void excluir(int id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete("filmes", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }
}