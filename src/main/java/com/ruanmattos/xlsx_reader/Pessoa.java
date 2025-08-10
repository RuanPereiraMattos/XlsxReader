package com.ruanmattos.xlsx_reader;

import com.google.gson.JsonObject;

import java.sql.Date;

public class Pessoa {
    private final Integer id;
    private String nome;
    private String cidade;
    private String email;
    private String cep;
    private String endereco;
    private String pais;
    private String usuario;
    private String telefone;
    private Date data_nascimento;
    private Integer cargo_id;

    public Pessoa(Integer id, String nome, String cidade, String email, String cep, String endereco, String pais, String usuario, String telefone, Date data_nascimento, Integer cargo_id) {
        this.id = id;
        this.nome = nome;
        this.cidade = cidade;
        this.email = email;
        this.cep = cep;
        this.endereco = endereco;
        this.pais = pais;
        this.usuario = usuario;
        this.telefone = telefone;
        this.data_nascimento = data_nascimento;
        this.cargo_id = cargo_id;
    }

    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Date getData_nascimento() {
        return data_nascimento;
    }

    public void setData_nascimento(Date data_nascimento) {
        this.data_nascimento = data_nascimento;
    }

    public Integer getCargo_id() {
        return cargo_id;
    }

    public void setCargo_id(Integer cargo_id) {
        this.cargo_id = cargo_id;
    }

    @Override
    public String toString() {
        return "Pessoa{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", cidade='" + cidade + '\'' +
                ", email='" + email + '\'' +
                ", cep='" + cep + '\'' +
                ", endereco='" + endereco + '\'' +
                ", pais='" + pais + '\'' +
                ", usuario='" + usuario + '\'' +
                ", telefone='" + telefone + '\'' +
                ", data_nascimento='" + data_nascimento + '\'' +
                ", cargo_id=" + cargo_id +
                '}';
    }

    public JsonObject toJson() {
        JsonObject jo = new JsonObject();
        jo.addProperty("id", this.id);
        jo.addProperty("nome", this.nome);
        jo.addProperty("cidade", this.cidade);
        jo.addProperty("email", this.email);
        jo.addProperty("cep", this.cep);
        jo.addProperty("endereco", this.endereco);
        jo.addProperty("pais", this.pais);
        jo.addProperty("usuario", this.usuario);
        jo.addProperty("telefone", this.telefone);
        jo.addProperty("data_nascimento", this.data_nascimento.toString());
        jo.addProperty("cargo_id", this.cargo_id);
        return jo;
    }
}
