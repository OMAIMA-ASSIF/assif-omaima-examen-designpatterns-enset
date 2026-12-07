package net.omaima.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@ComponentScan(basePackages = "net.omaima")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AppConfig {
}
