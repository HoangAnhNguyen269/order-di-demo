package com.example.didemoproj.config;

import com.clickhouse.jdbc.ClickHouseDataSource;
import java.sql.SQLException;
import java.util.Properties;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class DataSourceConfig {

    // 1) Properties cho Postgres, đọc từ spring.datasource.*
    @Bean
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties postgresDataSourceProperties() {
        return new DataSourceProperties();
    }

    // 2) DataSource chính cho JPA/Hibernate (Hikari sẽ dùng cái này)
    @Bean
    @Primary
    public DataSource postgresDataSource(DataSourceProperties postgresDataSourceProperties) {
        // DataSourceBuilder sẽ build từ url/username/password đã bind ở trên
        return postgresDataSourceProperties.initializeDataSourceBuilder().build();
    }

    // 3) DataSource/Client cho ClickHouse, KHÔNG phải primary
    @Bean
    public ClickHouseDataSource clickHouseDataSource(
            @Value("${clickhouse.url}") String url,
            @Value("${clickhouse.username:default}") String username,
            @Value("${clickhouse.password:}") String password
    ) throws SQLException {
        Properties props = new Properties();
        if (username != null && !username.isBlank()) {
            props.setProperty("user", username);
        }
        if (password != null && !password.isBlank()) {
            props.setProperty("password", password);
        }
        return new ClickHouseDataSource(url, props);
    }
}