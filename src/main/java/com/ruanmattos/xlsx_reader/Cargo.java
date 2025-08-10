package com.ruanmattos.xlsx_reader;

import com.google.gson.JsonObject;

/**
 * Class created to be able to read Cargo sheet and organize the data before sql injection
 */
public class Cargo {

    private final Integer id;
    private String nome;

    /**
     * Default constructor to receive the information form Cargo function from Main class and store id and nome from sheet Cargo to later do sql injection
     *
     * @param id   id from cargo sheet
     * @param nome nome from cargo sheet
     */
    public Cargo(Integer id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    /**
     * As the name of this function suggest, it returns this Cargo id
     *
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * As the name of this function suggest, it returns this Cargo nome
     *
     * @return nome
     */
    public String getNome() {
        return nome;
    }

    /**
     * Function used to set or change the cargo name after the class construction been called with default constructor
     *
     * @param nome the 'new' name of the cargo
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Function used only to show from a organized way cargo information
     *
     * @return String containing Cargo Id and Nome in a formatted way
     */
    @Override
    public String toString() {
        return "Cargo{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                '}';
    }

    /**
     * Used to generate JsonObject with cargo class information so when the json file is generated, it's only call new Gson().toJson() and pass this function return statement and done
     *
     * @return JsonObject containing id and nome information
     */
    public JsonObject toJson() {
        JsonObject jo = new JsonObject();
        jo.addProperty("id", this.id);
        jo.addProperty("nome", this.nome);
        return jo;
    }
}
