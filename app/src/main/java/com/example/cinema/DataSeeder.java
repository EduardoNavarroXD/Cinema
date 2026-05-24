package com.example.cinema;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import com.example.cinema.database.DatabaseHelper;

public class DataSeeder {

    public static void popular(Context context) {
        DatabaseHelper helper = new DatabaseHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();

        // evita duplicar dados se já existir
        android.database.Cursor check = db.rawQuery("SELECT COUNT(*) FROM filmes", null);
        check.moveToFirst();
        int count = check.getInt(0);
        check.close();
        if (count > 0) { db.close(); return; }

        // ─── FILMES ───────────────────────────────────────────────
        db.execSQL("INSERT INTO filmes (titulo, genero, duracao) VALUES ('Duna: Parte Dois', 'Ficção Científica', 167)");
        db.execSQL("INSERT INTO filmes (titulo, genero, duracao) VALUES ('Ainda Estou Aqui', 'Drama', 135)");
        db.execSQL("INSERT INTO filmes (titulo, genero, duracao) VALUES ('Divertida Mente 2', 'Animação', 102)");
        db.execSQL("INSERT INTO filmes (titulo, genero, duracao) VALUES ('Furiosa: Uma Saga Mad Max', 'Ação', 148)");
        db.execSQL("INSERT INTO filmes (titulo, genero, duracao) VALUES ('A Substância', 'Terror', 141)");
        db.execSQL("INSERT INTO filmes (titulo, genero, duracao) VALUES ('Robô Selvagem', 'Animação', 102)");
        db.execSQL("INSERT INTO filmes (titulo, genero, duracao) VALUES ('Alien: Romulus', 'Terror', 119)");
        db.execSQL("INSERT INTO filmes (titulo, genero, duracao) VALUES ('Deadpool & Wolverine', 'Ação', 128)");

        // ─── SALAS ────────────────────────────────────────────────
        db.execSQL("INSERT INTO salas (numero, capacidade, recursos) VALUES (1, 120, 'IMAX, Dolby Atmos')");
        db.execSQL("INSERT INTO salas (numero, capacidade, recursos) VALUES (2, 80, '3D, Som Surround')");
        db.execSQL("INSERT INTO salas (numero, capacidade, recursos) VALUES (3, 60, 'Standard')");

        // ─── SESSÕES ──────────────────────────────────────────────
        // Duna: Parte Dois (id=1) — Sala IMAX
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (1, 1, '14:00', '25/05/2026', 45.00)");
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (1, 1, '18:30', '25/05/2026', 50.00)");
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (1, 1, '21:45', '25/05/2026', 50.00)");

        // Ainda Estou Aqui (id=2)
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (2, 2, '15:00', '25/05/2026', 35.00)");
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (2, 2, '19:00', '25/05/2026', 35.00)");

        // Divertida Mente 2 (id=3)
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (3, 3, '13:00', '25/05/2026', 30.00)");
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (3, 3, '16:00', '25/05/2026', 30.00)");

        // Furiosa (id=4)
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (4, 1, '20:00', '25/05/2026', 45.00)");

        // A Substância (id=5)
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (5, 2, '21:30', '25/05/2026', 38.00)");

        // Deadpool & Wolverine (id=8)
        db.execSQL("INSERT INTO sessoes (filme_id, sala_id, horario, data, preco_base) VALUES (8, 1, '22:00', '25/05/2026', 50.00)");

        // ─── CLIENTES ─────────────────────────────────────────────
        db.execSQL("INSERT INTO clientes (nome, email, telefone) VALUES ('Ana Silva', 'ana@email.com', '11999990001')");
        db.execSQL("INSERT INTO clientes (nome, email, telefone) VALUES ('Carlos Souza', 'carlos@email.com', '11999990002')");
        db.execSQL("INSERT INTO clientes (nome, email, telefone) VALUES ('Mariana Lima', 'mari@email.com', '11999990003')");

        // ─── CARTÕES FIDELIDADE ───────────────────────────────────
        db.execSQL("INSERT INTO cartoes_fidelidade (cliente_id, numero, pontos) VALUES (1, 'CIN-AA001', 120)");
        db.execSQL("INSERT INTO cartoes_fidelidade (cliente_id, numero, pontos) VALUES (2, 'CIN-BB002', 50)");
        db.execSQL("INSERT INTO cartoes_fidelidade (cliente_id, numero, pontos) VALUES (3, 'CIN-CC003', 200)");

        // ─── INGRESSOS EXEMPLO ────────────────────────────────────
        db.execSQL("INSERT INTO ingressos (sessao_id, cliente_id, assento, valor, tipo) VALUES (1, 1, 'A1', 45.00, 'Inteira')");
        db.execSQL("INSERT INTO ingressos (sessao_id, cliente_id, assento, valor, tipo) VALUES (1, 2, 'A2', 22.50, 'Meia-entrada')");
        db.execSQL("INSERT INTO ingressos (sessao_id, cliente_id, assento, valor, tipo) VALUES (4, 3, 'B5', 35.00, 'Inteira')");

        db.close();
    }
}