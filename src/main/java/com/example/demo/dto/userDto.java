package com.example.demo.dto;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
public class userDto {
    private Long id;
    private String name;
    private String age;
}
