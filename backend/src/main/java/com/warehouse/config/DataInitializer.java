package com.warehouse.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.warehouse.entity.User;
import com.warehouse.entity.Warehouse;
import com.warehouse.mapper.UserMapper;
import com.warehouse.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final WarehouseMapper warehouseMapper;
    private final PasswordEncoder passwordEncoder;
    private final DataSource dataSource;

    @Override
    public void run(String... args) {
        initUsers();
        initSampleData();
    }

    private void initUsers() {
        initUser("admin", "admin123", "\u7cfb\u7edf\u7ba1\u7406\u5458", "ADMIN");
        initUser("manager", "admin123", "\u4ed3\u5e93\u7ecf\u7406", "MANAGER");
        initUser("operator", "admin123", "\u4ed3\u5e93\u64cd\u4f5c\u5458", "OPERATOR");

        fixUserRealNames();
    }

    private void initUser(String username, String password, String realName, String role) {
        User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (existing == null) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setRealName(realName);
            user.setRole(role);
            user.setStatus(1);
            userMapper.insert(user);
            log.info("\u521d\u59cb\u5316\u7528\u6237: {} ({})", username, role);
        }
    }

    private void fixUserRealNames() {
        try {
            User admin = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
            if (admin != null && !"\u7cfb\u7edf\u7ba1\u7406\u5458".equals(admin.getRealName())) {
                admin.setRealName("\u7cfb\u7edf\u7ba1\u7406\u5458");
                userMapper.updateById(admin);
                log.info("\u4fee\u590d\u7528\u6237 admin \u7684\u663e\u793a\u540d\u79f0");
            }
            User manager = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, "manager"));
            if (manager != null && !"\u4ed3\u5e93\u7ecf\u7406".equals(manager.getRealName())) {
                manager.setRealName("\u4ed3\u5e93\u7ecf\u7406");
                userMapper.updateById(manager);
                log.info("\u4fee\u590d\u7528\u6237 manager \u7684\u663e\u793a\u540d\u79f0");
            }
            User operator = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, "operator"));
            if (operator != null && !"\u4ed3\u5e93\u64cd\u4f5c\u5458".equals(operator.getRealName())) {
                operator.setRealName("\u4ed3\u5e93\u64cd\u4f5c\u5458");
                userMapper.updateById(operator);
                log.info("\u4fee\u590d\u7528\u6237 operator \u7684\u663e\u793a\u540d\u79f0");
            }
        } catch (Exception e) {
            log.warn("\u4fee\u590d\u7528\u6237\u540d\u79f0\u65f6\u51fa\u9519: {}", e.getMessage());
        }
    }

    private void initSampleData() {
        try {
            Long warehouseCount = warehouseMapper.selectCount(null);
            if (warehouseCount != null && warehouseCount > 0) {
                log.info("\u793a\u4f8b\u6570\u636e\u5df2\u5b58\u5728\uff0c\u8df3\u8fc7\u521d\u59cb\u5316");
                return;
            }

            log.info("\u5f00\u59cb\u521d\u59cb\u5316\u793a\u4f8b\u6570\u636e...");
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(new ClassPathResource("init-data.sql"));
            populator.setSqlScriptEncoding("UTF-8");
            populator.setSeparator(";");
            populator.setContinueOnError(false);
            populator.execute(dataSource);
            log.info("\u793a\u4f8b\u6570\u636e\u521d\u59cb\u5316\u5b8c\u6210\uff01\u5305\u62ec\u4ed3\u5e93\u3001\u5546\u54c1\u3001\u5e93\u5b58\u3001\u5165\u5e93\u5355\u3001\u51fa\u5e93\u5355\u3001\u76d8\u70b9\u5355\u7b49\u6570\u636e");
        } catch (Exception e) {
            log.error("\u793a\u4f8b\u6570\u636e\u521d\u59cb\u5316\u5931\u8d25: {}", e.getMessage(), e);
        }
    }
}
