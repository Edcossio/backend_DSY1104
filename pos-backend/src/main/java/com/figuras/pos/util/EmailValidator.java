package com.figuras.pos.util;

import java.util.Arrays;
import java.util.List;

public class EmailValidator {

    private static final List<String> DOMINIOS_PERMITIDOS = Arrays.asList(
            "@duoc.cl", "@gmail.com", "@shinobi7.cl", "@7shinobi.cl"
    );

    public static boolean esDominioPermitido(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            return false;
        }
        String correoLower = correo.toLowerCase().trim();
        return DOMINIOS_PERMITIDOS.stream().anyMatch(correoLower::endsWith);
    }
}