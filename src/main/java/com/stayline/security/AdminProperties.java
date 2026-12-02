package com.stayline.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("stayline.admin")
public record AdminProperties(String email, String password) {
}
