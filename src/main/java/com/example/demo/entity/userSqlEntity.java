package com.example.demo.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

public class userSqlEntity {
    private Long id;

    private String name;
    private String age;
}
