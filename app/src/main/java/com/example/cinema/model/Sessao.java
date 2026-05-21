package com.example.cinema.model;

public class Sessao {
    private int id;
    private int filmeId;
    private int salaId;
    private String horario;
    private String data;
    private double precoBase;
    private String nomeFilme;

    public Sessao() {}
    public Sessao(int filmeId, int salaId, String horario, String data, double precoBase) {
        this.filmeId = filmeId;
        this.salaId = salaId;
        this.horario = horario;
        this.data = data;
        this.precoBase = precoBase;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFilmeId() { return filmeId; }
    public void setFilmeId(int filmeId) { this.filmeId = filmeId; }
    public int getSalaId() { return salaId; }
    public void setSalaId(int salaId) { this.salaId = salaId; }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
    public double getPrecoBase() { return precoBase; }
    public void setPrecoBase(double precoBase) { this.precoBase = precoBase; }
    public String getNomeFilme() { return nomeFilme; }
    public void setNomeFilme(String nomeFilme) { this.nomeFilme = nomeFilme; }
}