package org.smrp.models;

import java.util.ArrayList;
import java.util.List;

import io.vertx.mutiny.sqlclient.Row;
import io.vertx.mutiny.sqlclient.RowSet;


public class Role {

    private Long id;
    private String name;

    public static Role fromRow(Row row) {
        Role role = new Role();
        role.setId(row.getLong("id"));
        role.setName(row.getString("name"));
        return role;
    }

    public static List<Role> fromRows(RowSet<Row> rows) {
        List<Role> result = new ArrayList<>(rows.size());
        for (Row row : rows) {
            result.add(fromRow(row));
        }
        return result;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}
