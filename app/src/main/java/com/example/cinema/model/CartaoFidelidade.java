package com.example.cinema.model;

public class CartaoFidelidade {
    private int id;
    private int clienteId;
    private int pontos;
    private String numero;

    public CartaoFidelidade() {}
    public CartaoFidelidade(int clienteId, String numero) {
        this.clienteId = clienteId;
        this.numero = numero;
        this.pontos = 0;
    }

    public void adicionarPontos(int quantidade) { this.pontos += quantidade; }

    public boolean resgatarPontos(int quantidade) {
        if (pontos >= quantidade) { pontos -= quantidade; return true; }
        return false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    public int getPontos() { return pontos; }
    public void setPontos(int pontos) { this.pontos = pontos; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
}