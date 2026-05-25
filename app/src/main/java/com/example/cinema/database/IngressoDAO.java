package com.example.cinema.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.cinema.model.Ingresso;
import java.util.ArrayList;
import java.util.List;

public class IngressoDAO {
    private final DatabaseHelper helper;

    public void limparPorCliente(int clienteId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete("ingressos", "cliente_id=?", new String[]{String.valueOf(clienteId)});
        db.close();
    }

    public IngressoDAO(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long inserir(Ingresso ingresso) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("sessao_id", ingresso.getSessaoId());
        cv.put("cliente_id", ingresso.getClienteId());
        cv.put("assento", ingresso.getAssento());
        cv.put("valor", ingresso.getValor());
        cv.put("tipo", ingresso.getTipo());
        long id = db.insert("ingressos", null, cv);
        db.close();
        return id;
    }

    public List<Ingresso> listarPorCliente(int clienteId) {
        List<Ingresso> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM ingressos WHERE cliente_id=?",
                new String[]{String.valueOf(clienteId)});
        while (cursor.moveToNext()) {
            Ingresso i = new Ingresso();
            i.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            i.setSessaoId(cursor.getInt(cursor.getColumnIndexOrThrow("sessao_id")));
            i.setClienteId(cursor.getInt(cursor.getColumnIndexOrThrow("cliente_id")));
            i.setAssento(cursor.getString(cursor.getColumnIndexOrThrow("assento")));
            i.setValor(cursor.getDouble(cursor.getColumnIndexOrThrow("valor")));
            i.setTipo(cursor.getString(cursor.getColumnIndexOrThrow("tipo")));
            lista.add(i);
        }
        cursor.close();
        db.close();
        return lista;
    }
}