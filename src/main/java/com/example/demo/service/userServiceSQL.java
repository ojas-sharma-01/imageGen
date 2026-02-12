package com.example.demo.service;

import com.example.demo.entity.orderSqlEntity;
import com.example.demo.entity.addressSqlEntity;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class userServiceSQL {


//    RowMapper<userSqlEntity> userRowMapper = (rs, rowNum) -> {
//        userSqlEntity u = new userSqlEntity();
//        u.setId(rs.getLong("id"));
//        u.setName(rs.getString("name"));
//        u.setAge(rs.getString("age"));
//        return u;
//    };

    RowMapper<addressSqlEntity> addressRowMapper = (rs, rowNum) -> {
        addressSqlEntity u = new addressSqlEntity();
        u.setName(rs.getString("name"));
        u.setCity(rs.getString("city"));
        return u;
    };

    RowMapper<orderSqlEntity> orderRowMapper = (rs, rowNum) -> {
        orderSqlEntity u = new orderSqlEntity();
        u.setName(rs.getString("name"));
        u.setitc(rs.getString("item_count"));
        u.setDate(rs.getString("date"));
        return u;
    };

    @Autowired
    @Qualifier("jdbc1")
    private JdbcTemplate jdbc1;

    @Autowired
    @Qualifier("jdbc2")
    private JdbcTemplate jdbc2;
    @Autowired
    private ModelMapper modelMapper;

//    @Autowired
//    private userRepositorySql userRepositorySql;

//    public void saveUser (userDto user) {
//        userSqlEntity userEntity = modelMapper.map(user, userSqlEntity.class);
//        userRepositorySql.save(userEntity);
//
//        log.info("${}, ${}", user.getName(), user.getAge());
//    }

//    public java.util.List<userSqlEntity> getUsers() {
//        String sql = "SELECT * FROM userssss";
//
//        return jdbc1.query(sql, userRowMapper);
//    }

//    public java.util.List<addressSqlEntity> getUsersAddress() {
//        String sql = "SELECT u.name, a.city FROM userssss u, address a where u.id = a.id";
//
//        return jdbc1.query(sql, addressRowMapper);
//    }

//    public java.util.List<orderSqlEntity> getLast3Orders(userSqlEntity user) {
//        Long id = user.getId();
//
//        String sql = "SELECT  FROM userssss u, orders o where u.id = o.id and u.id = ${id} SORT BY o.date DESC limit(3)";
//
//        return jdbc1.query(sql, orderRowMapper);
//    }

//    public Boolean deleteUserSql (String id) {
//        String sql = "DELETE FROM users WHERE id = ?";
//
//        jdbc1.update(sql, id);
//        return true;
//    }
}
