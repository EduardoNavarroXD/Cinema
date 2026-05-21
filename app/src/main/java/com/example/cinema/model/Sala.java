package com.example.cinema.model;

public class Sala {
    private int id;
    private int numero;
    private int capacidade;
    private String recursos;

    public Sala() {}
    public Sala(int numero, int capacidade, String recursos) {
        this.numero = numero;
        this.capacidade = capacidade;
        this.recursos = recursos;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }
    public String getRecursos() { return recursos; }
    public void setRecursos(String recursos) { this.recursos = recursos; }
}