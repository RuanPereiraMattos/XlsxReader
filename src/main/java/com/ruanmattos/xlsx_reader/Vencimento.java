package com.ruanmattos.xlsx_reader;

import com.google.gson.JsonObject;

public class Vencimento {
    private final Integer id;
    private String descricao;
    private Integer valor;
    private VencimentoType tipo;

    public Vencimento(Integer id, String descricao, Integer valor, VencimentoType tipo) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
    }

    public Integer getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getValor() {
        return valor;
    }

    public void setValor(Integer valor) {
        this.valor = valor;
    }

    public VencimentoType getTipo() {
        return tipo;
    }

    public void setTipo(VencimentoType tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return "Vencimentos{" +
                "id=" + id +
                ", descricao='" + descricao + '\'' +
                ", valor=" + valor +
                ", tipo=" + tipo +
                '}';
    }

    public JsonObject toJson() {
        JsonObject jo = new JsonObject();
        jo.addProperty("id", this.id);
        jo.addProperty("descricao", this.descricao);
        jo.addProperty("valor", this.valor);
        jo.addProperty("tipo", this.tipo.toString());
        return jo;
    }
}
