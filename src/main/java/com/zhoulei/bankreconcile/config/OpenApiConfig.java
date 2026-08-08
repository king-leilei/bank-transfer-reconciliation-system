package com.zhoulei.bankreconcile.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI bankOpenApi() {
        return new OpenAPI().info(new Info()
                .title("银行转账与对账管理系统 API")
                .version("1.0.0")
                .description("用于演示账户管理、转账幂等控制与日终对账的后端接口。")
                .license(new License().name("Demo Project")));
    }
}
