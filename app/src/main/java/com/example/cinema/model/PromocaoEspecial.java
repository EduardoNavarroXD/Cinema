package com.example.cinema.model;

public class PromocaoEspecial extends Promocao {
    private boolean apenasParaFidelidade;

    public PromocaoEspecial() {}
    public PromocaoEspecial(String nome, double percentual, String dia,
                            String tipoSessao, boolean apenasParaFidelidade) {
        super(nome, percentual, dia, tipoSessao);
        this.apenasParaFidelidade = apenasParaFidelidade;
    }

    public boolean isApenasParaFidelidade() { return apenasParaFidelidade; }
    public void setApenasParaFidelidade(boolean v) { this.apenasParaFidelidade = v; }

    @Override
    public String getDescricaoDesconto() {
        String base = super.getDescricaoDesconto();
        return apenasParaFidelidade ? base + " (exclusivo fidelidade)" : base;
    }
}