package com.hubu.cloud.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Override
    public void run(String... args) throws Exception {
        // 数据初始化已移除，不再自动生成测试数据
        // 兼职信息将通过后台管理界面手动发布
        logger.info("数据初始化组件已启动，等待管理员发布兼职信息");
    }
}
