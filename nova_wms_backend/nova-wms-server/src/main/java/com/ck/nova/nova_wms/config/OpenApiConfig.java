package com.ck.nova.nova_wms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger 文档配置
 * 访问地址：http://localhost:8084/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI novaWmsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("星辰 WMS 仓库管理系统 API 文档")
                        .description("数据库原理课程设计后端接口文档：覆盖出库核心闭环（防超卖/FEFO/波次短拣/一单多包）、轻量入库、基础资料、库存预警流水、多维统计及系统备份恢复。调试受保护接口前请先调用 /api/auth/login 获取 token，再点击右上角 Authorize 填入。")
                        .version("v1.0.0")
                        .contact(new Contact().name("星辰 WMS 课设项目组")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(BEARER_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("Token")
                                        .description("登录后返回的 Token，直接粘贴即可，无需手动加 Bearer 前缀")));
    }
}
