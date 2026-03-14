package com.riskcontrol.application.config;

import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component
public class DataSourceProperties {

    private String url;

    private String username;

    private String password;

    private String driverClassName = "com.mysql.cj.jdbc.Driver";

    private int initialSize = 5;

    private int minIdle = 5;

    private int maxActive = 20;

    private long maxWait = 60000;

    private long timeBetweenEvictionRunsMillis = 60000;

    private long minEvictableIdleTimeMillis = 300000;

    private String validationQuery = "SELECT 1";

    private boolean testWhileIdle = true;

    private boolean testOnBorrow = false;

    private boolean testOnReturn = false;

    private boolean poolPreparedStatements = true;

    private int maxPoolPreparedStatementPerConnectionSize = 20;

    private String filters = "stat,wall,log4j";

    private String connectionProperties = "druid.stat.mergeSql=true;druid.stat.slowSqlMillis=5000";
}
