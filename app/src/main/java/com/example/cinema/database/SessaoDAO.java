package com.example.cinema.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.cinema.model.Sessao;
import java.util.ArrayList;
import java.util.List;

public class SessaoDAO {
    private final DatabaseHelper helper;

    public SessaoDAO(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long inserir(Sessao sessao) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("filme_id", sessao.getFilmeId());
        cv.put("sala_id", sessao.getSalaId());
        cv.put("horario", sessao.getHorario());
        cv.put("data", sessao.getData());
        cv.put("preco_base", sessao.getPrecoBase());
        long id = db.insert("sessoes", null, cv);
        db.close();
        return id;
    }

    public List<Sessao> listarTodas() {
        List<Sessao> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT s.*, f.titulo as nome_filme FROM sessoes s " +
                        "JOIN filmes f ON s.filme_id = f.id ORDER BY s.data, s.horario", null);
        while (cursor.moveToNext()) {
            Sessao s = new Sessao();
            s.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            s.setFilmeId(cursor.getInt(cursor.getColumnIndexOrThrow("filme_id")));
            s.setSalaId(cursor.getInt(cursor.getColumnIndexOrThrow("sala_id")));
            s.setHorario(cursor.getString(cursor.getColumnIndexOrThrow("horario")));
            s.setData(cursor.getString(cursor.getColumnIndexOrThrow("data")));
            s.setPrecoBase(cursor.getDouble(cursor.getColumnIndexOrThrow("preco_base")));
            s.setNomeFilme(cursor.getString(cursor.getColumnIndexOrThrow("nome_filme")));
            lista.add(s);
        }
        cursor.close();
        db.close();
        return lista;
    }

    public void excluir(int id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete("sessoes", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }
}