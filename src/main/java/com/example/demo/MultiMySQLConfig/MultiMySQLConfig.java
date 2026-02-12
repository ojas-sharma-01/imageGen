package com.example.demo.MultiMySQLConfig;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class MultiMySQLConfig {

    @Bean(name = "ds1")
    @ConfigurationProperties(prefix = "spring.datasource.db1")
    public DataSource dataSource1() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "ds2")
    @ConfigurationProperties(prefix = "spring.datasource.db2")
    public DataSource dataSource2() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "jdbc1")
    public JdbcTemplate jdbcTemplate1(@Qualifier("ds1") DataSource ds) {
        return new JdbcTemplate(ds);
    }

    @Bean(name = "jdbc2")
    public JdbcTemplate jdbcTemplate2(@Qualifier("ds2") DataSource ds) {
        return new JdbcTemplate(ds);
    }
}
