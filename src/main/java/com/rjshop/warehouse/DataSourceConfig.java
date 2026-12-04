package com.rjshop.warehouse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/** Two SQL Server data sources: ORDERS_DB and AUDIT_DB. */
@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("orders.datasource")
    public DataSource ordersDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    @ConfigurationProperties("audit.datasource")
    public DataSource auditDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public JdbcTemplate ordersJdbc(@Qualifier("ordersDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }

    @Bean
    public JdbcTemplate auditJdbc(@Qualifier("auditDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }
}
