package org.example.privateclubqe.logger;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("@annotation(LogExecution)")
    public void logMethod() {}

    @Before("logMethod()")
    public void logBefore(JoinPoint jp) {
        log.info(jp.getSignature().toShortString() + " начал выполнение");
    }

    @AfterThrowing(value = "logMethod()", throwing = "ex")
    public void logAfterThrowing(JoinPoint jp, RuntimeException ex) {
        log.error("{}: {}", ex.getClass().getSimpleName(), ex.getMessage());
    }

}
