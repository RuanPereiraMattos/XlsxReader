package com.ruanmattos.xlsx_reader;

import com.google.gson.JsonObject;

/**
 * Class created to be able to read CargoVencimentos sheet and organize the data before sql injection
 */
public class CargoVencimento {

    private final Integer id;
    private Integer cargo_id;
    private Integer vencimento_id;

    /**
     * Default constructor to receive the information form CargoVencimentos function from Main class and store id and nome from sheet CargoVencimentos to later do sql injection
     *
     * @param id            id from cargo sheet
     * @param cargo_id      cargo_id from cargo sheet
     * @param vencimento_id vencimento_id from cargo sheet
     */
    public CargoVencimento(Integer id, Integer cargo_id, Integer vencimento_id) {
        this.id = id;
        this.cargo_id = cargo_id;
        this.vencimento_id = vencimento_id;
    }

    /**
     * As the name of this function suggest, it returns this CargoVencimento id
     *
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * As the name of this function suggest, it returns this CargoVencimento cargo_id
     *
     * @return cargo_id
     */
    public Integer getCargo_id() {
        return cargo_id;
    }

    public void setCargo_id(Integer cargo_id) {
        this.cargo_id = cargo_id;
    }

    public Integer getVencimento_id() {
        return vencimento_id;
    }

    public void setVencimento_id(Integer vencimento_id) {
        this.vencimento_id = vencimento_id;
    }

    @Override
    public String toString() {
        return "CargoVencimento{" +
                "id=" + id +
                ", cargo_id=" + cargo_id +
                ", vencimento_id=" + vencimento_id +
                '}';
    }

    public JsonObject toJson() {
        JsonObject jo = new JsonObject();
        jo.addProperty("id", this.id);
        jo.addProperty("cargo_id", this.cargo_id);
        jo.addProperty("vencimento_id", this.vencimento_id);
        return jo;
    }
}
