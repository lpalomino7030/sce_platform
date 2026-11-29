package com.sce.platform.users.service;
import org.springframework.stereotype.Component;
@Component
public class IdentifierGenerator {
    public String generar(String usuario, String tenant) {
        return usuario + "@" + tenant;
    }
}