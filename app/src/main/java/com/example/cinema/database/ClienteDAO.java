package com.example.cinema.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.cinema.model.CartaoFidelidade;
import com.example.cinema.model.Cliente;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    private final DatabaseHelper helper;

    public ClienteDAO(Context context) {
        helper = new DatabaseHelper(context);
    }

    public long inserir(Cliente cliente) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nome", cliente.getNome());
        cv.put("email", cliente.getEmail());
        cv.put("telefone", cliente.getTelefone());
        long id = db.insert("clientes", null, cv);
        db.close();
        return id;
    }

    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM clientes ORDER BY nome", null);
        while (cursor.moveToNext()) {
            Cliente c = new Cliente();
            c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            c.setNome(cursor.getString(cursor.getColumnIndexOrThrow("nome")));
            c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            c.setTelefone(cursor.getString(cursor.getColumnIndexOrThrow("telefone")));
            lista.add(c);
        }
        cursor.close();
        db.close();
        return lista;
    }

    public void excluir(int id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete("clientes", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public long inserirCartao(CartaoFidelidade cartao) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("cliente_id", cartao.getClienteId());
        cv.put("numero", cartao.getNumero());
        cv.put("pontos", cartao.getPontos());
        long id = db.insert("cartoes_fidelidade", null, cv);
        db.close();
        return id;
    }

    public CartaoFidelidade buscarCartaoPorCliente(int clienteId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM cartoes_fidelidade WHERE cliente_id=?",
                new String[]{String.valueOf(clienteId)});
        CartaoFidelidade cartao = null;
        if (cursor.moveToFirst()) {
            cartao = new CartaoFidelidade();
            cartao.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            cartao.setClienteId(clienteId);
            cartao.setNumero(cursor.getString(cursor.getColumnIndexOrThrow("numero")));
            cartao.setPontos(cursor.getInt(cursor.getColumnIndexOrThrow("pontos")));
        }
        cursor.close();
        db.close();
        return cartao;
    }

    public void atualizarPontos(int clienteId, int pontos) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("pontos", pontos);
        db.update("cartoes_fidelidade", cv, "cliente_id=?",
                new String[]{String.valueOf(clienteId)});
        db.close();
    }

    public void atualizar(Cliente cliente) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nome", cliente.getNome());
        cv.put("email", cliente.getEmail());
        cv.put("telefone", cliente.getTelefone());
        db.update("clientes", cv, "id=?", new String[]{String.valueOf(cliente.getId())});
        db.close();
    }
}