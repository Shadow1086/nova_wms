package com.ck.nova.nova_wms;

import org.springframework.boot.SpringApplication;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.ck.nova.nova_wms.mapper")
public class NovaWmsApplication {

	public static void main(String[] args) {
		SpringApplication.run(NovaWmsApplication.class, args);
	}

}
