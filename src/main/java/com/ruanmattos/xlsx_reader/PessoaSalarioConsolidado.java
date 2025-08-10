package com.ruanmattos.xlsx_reader;

public class PessoaSalarioConsolidado {

    private Integer id;
    private Integer pessoa_id;
    private String nome_pessoa;
    private String cargo_pessoa;
    private Integer salario;

    public PessoaSalarioConsolidado(Integer id, Integer pessoa_id, String nome_pessoa, String cargo_pessoa, Integer salario) {
        this.id = id;
        this.pessoa_id = pessoa_id;
        this.nome_pessoa = nome_pessoa;
        this.cargo_pessoa = cargo_pessoa;
        this.salario = salario;
    }

    public PessoaSalarioConsolidado(Integer pessoa_id, String nome_pessoa, String cargo_pessoa, Integer salario) {
        this.pessoa_id = pessoa_id;
        this.nome_pessoa = nome_pessoa;
        this.cargo_pessoa = cargo_pessoa;
        this.salario = salario;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPessoa_id() {
        return pessoa_id;
    }

    public void setPessoa_id(Integer pessoa_id) {
        this.pessoa_id = pessoa_id;
    }

    public String getNome_pessoa() {
        return nome_pessoa;
    }

    public void setNome_pessoa(String nome_pessoa) {
        this.nome_pessoa = nome_pessoa;
    }

    public String getCargo_pessoa() {
        return cargo_pessoa;
    }

    public void setCargo_pessoa(String cargo_pessoa) {
        this.cargo_pessoa = cargo_pessoa;
    }

    public Integer getSalario() {
        return salario;
    }

    public void setSalario(Integer salario) {
        this.salario = salario;
    }
}
