package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TableDto {
    private String name;
    private List<String> columns;
    private List<List<Object>> rows;

    public TableDto() {}

    public TableDto(String name, List<String> columns, List<List<Object>> rows) {
        this.name = name;
        this.columns = columns;
        this.rows = rows;
    }

    public String name() { return name; }
    public List<String> columns() { return columns; }
    public List<List<Object>> rows() { return rows; }
}
