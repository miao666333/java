package com.gccloud.idc;

import com.gccloud.idc.common.IdcConstant;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 实现功能【一线直通车启动类】
 *
 * @author hu.hongdou
 * @date 2022/6/9 10:34
 */
@SpringBootApplication(scanBasePackages = {IdcConstant.GC_STARTER_PACKAGES, IdcConstant.IDC_PACKAGES})
// @MapperScan(value = {IdcConstant.IDC_DAO_PACKAGES})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {IdcConstant.GC_STARTER_PACKAGES})
@EnableScheduling
public class AgentGatewayRunApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentGatewayRunApplication.class, args);
    }

}
