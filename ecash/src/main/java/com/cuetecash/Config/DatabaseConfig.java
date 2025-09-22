package com.cuetecash.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class DatabaseConfig {
    // This class ensures that transaction management is properly enabled
    // Spring Boot will handle the rest automatically
}
