package com.warehouse.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warehouse.entity.OperationLog;
import com.warehouse.mapper.OperationLogMapper;
import com.warehouse.service.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;
    private final KafkaProducerService kafkaProducerService;

    @Pointcut("execution(* com.warehouse.controller..*.*(..))")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String method = joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName();

        Object result;
        String resultStr = "SUCCESS";
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            resultStr = "ERROR: " + e.getMessage();
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - start;
            try {
                saveLog(method, joinPoint.getArgs(), resultStr, duration);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
        return result;
    }

    private void saveLog(String method, Object[] args, String result, long duration) {
        OperationLog opLog = new OperationLog();
        String className = method.substring(method.lastIndexOf('.', method.lastIndexOf('.') - 1) + 1);
        opLog.setModule(getModule(className));
        opLog.setOperation(className);
        opLog.setMethod(method);

        try {
            String params = objectMapper.writeValueAsString(args);
            opLog.setParams(params.length() > 2000 ? params.substring(0, 2000) : params);
        } catch (Exception ignored) {}

        opLog.setResult(result.length() > 500 ? result.substring(0, 500) : result);
        opLog.setDuration(duration);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            opLog.setOperator(auth.getName());
        }

        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            opLog.setIp(request.getRemoteAddr());
        }

        operationLogMapper.insert(opLog);

        // 同步发送到Kafka
        kafkaProducerService.sendOperationLogEvent(
                opLog.getModule(), opLog.getOperation(), opLog.getOperator(), opLog.getDuration());
    }

    private String getModule(String className) {
        if (className.contains("Inbound")) return "入库管理";
        if (className.contains("Outbound")) return "出库管理";
        if (className.contains("StockCheck")) return "库存盘点";
        if (className.contains("Inventory")) return "库存管理";
        if (className.contains("Product")) return "商品管理";
        if (className.contains("Warehouse")) return "仓库管理";
        if (className.contains("User")) return "用户管理";
        if (className.contains("Dashboard")) return "数据看板";
        if (className.contains("Auth")) return "认证管理";
        return "系统管理";
    }
}
