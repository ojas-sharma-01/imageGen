package com.example.demo.entity;

import lombok.Data;

import java.util.Date;

@Data
public class orderSqlEntity {
    private String name;
    private String item_count;
    private String date;

    public String getitc() {
        return item_count;
    }

    public void setitc(String itc) {
        this.item_count = itc;
    }
}
