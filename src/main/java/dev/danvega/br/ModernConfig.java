package dev.danvega.br;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(MessageServiceRegistrar.class)
public class ModernConfig {

    // other bean definitions here

}