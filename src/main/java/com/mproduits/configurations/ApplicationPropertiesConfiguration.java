package com.mproduits.configurations;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.cloud.context.config.annotation.RefreshScope;

@Component
@ConfigurationProperties(prefix = "mes-configs")
@RefreshScope
@Getter
@Setter
public class ApplicationPropertiesConfiguration {

    private int limitDeProduits;

}