package com.example.cinema.model;

public class Ingresso {
    private int id;
    private int sessaoId;
    private int clienteId;
    private String assento;
    private double valor;
    private String tipo;

    public Ingresso() {}
    public Ingresso(int sessaoId, int clienteId, String assento, double valor, String tipo) {
        this.sessaoId = sessaoId;
        this.clienteId = clienteId;
        this.assento = assento;
        this.valor = valor;
        this.tipo = tipo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getSessaoId() { return sessaoId; }
    public void setSessaoId(int sessaoId) { this.sessaoId = sessaoId; }
    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    public String getAssento() { return assento; }
    public void setAssento(String assento) { this.assento = assento; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}