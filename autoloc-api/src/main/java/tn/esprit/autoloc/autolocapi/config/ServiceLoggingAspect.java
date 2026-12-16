package tn.esprit.autoloc.autolocapi.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {

  private static final Logger log = LoggerFactory.getLogger(ServiceLoggingAspect.class);

  @Pointcut("execution(public * tn.esprit.autoloc.autolocapi.service..*.*(..))")
  public void serviceMethods() {
  }

  @Before("serviceMethods()")
  public void logMethodEntry(JoinPoint joinPoint) {
    log.info("Début de {} avec {} argument(s)",
      methodName(joinPoint), joinPoint.getArgs().length);
  }

  @Around("serviceMethods()")
  public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
    long start = System.nanoTime();
    try {
      return joinPoint.proceed();
    } finally {
      long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
      log.info("Durée d'exécution de {} : {} ms", methodName(joinPoint), elapsedMillis);
    }
  }

  @AfterReturning(pointcut = "serviceMethods()", returning = "result")
  public void logSuccessfulExecution(JoinPoint joinPoint, Object result) {
    String resultType = result == null ? "void/null" : result.getClass().getSimpleName();
    log.info("Exécution réussie de {} (résultat : {})", methodName(joinPoint), resultType);
  }

  @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
  public void logFailedExecution(JoinPoint joinPoint, Throwable exception) {
    log.error("Échec de {} : {}", methodName(joinPoint), exception.toString());
  }

  @After("serviceMethods()")
  public void logMethodExit(JoinPoint joinPoint) {
    log.info("Fin de {}", methodName(joinPoint));
  }

  private String methodName(JoinPoint joinPoint) {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    return signature.getDeclaringType().getSimpleName() + "." + signature.getName();
  }
}
