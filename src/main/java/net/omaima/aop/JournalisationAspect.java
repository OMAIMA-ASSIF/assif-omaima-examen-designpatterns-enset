package net.omaima.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

import java.util.logging.Level;
import java.util.logging.Logger;

@Aspect
@Component
@Order(1)
public class JournalisationAspect {
    private static final Logger LOGGER = Logger.getLogger(JournalisationAspect.class.getName());

    /** Journalise tous les appels publics aux beans de la couche application. */
    @Around("execution(public * net.omaima.application..*(..))")
    public Object journaliser(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String nomMethode = signature.getDeclaringType().getSimpleName() + "." + signature.getName();
        try {
            Object resultat = joinPoint.proceed();
            LOGGER.info(() -> nomMethode + " | issue=SUCCES");
            return resultat;
        } catch (Throwable exception) {
            LOGGER.log(Level.WARNING, nomMethode + " | issue=EXCEPTION | " + exception.getClass().getSimpleName()
                    + " : " + exception.getMessage());
            throw exception;
        }
    }
}
