package com.example.cinema.model;

import com.example.cinema.interfaces.Descontavel;

public class Promocao implements Descontavel {
    private int id;
    private String nome;
    private double percentualDesconto;
    private String diaSemana;
    private String tipoSessao;

    public Promocao() {}
    public Promocao(String nome, double percentualDesconto, String diaSemana, String tipoSessao) {
        this.nome = nome;
        this.percentualDesconto = percentualDesconto;
        this.diaSemana = diaSemana;
        this.tipoSessao = tipoSessao;
    }

    @Override
    public double aplicarDesconto(double valorOriginal) {
        return valorOriginal * (1 - percentualDesconto / 100);
    }

    @Override
    public String getDescricaoDesconto() {
        return nome + " — " + (int) percentualDesconto + "% de desconto";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public double getPercentualDesconto() { return percentualDesconto; }
    public void setPercentualDesconto(double p) { this.percentualDesconto = p; }
    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String dia) { this.diaSemana = dia; }
    public String getTipoSessao() { return tipoSessao; }
    public void setTipoSessao(String tipo) { this.tipoSessao = tipo; }
}