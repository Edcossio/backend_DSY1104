package com.figuras.pos.util;

public class RunValidator {

    private static final String RUN_REGEX = "^[0-9]{6,8}[0-9kK]{1}$";

    public static boolean esValido(String run) {
        if (run == null || run.trim().isEmpty()) {
            return false;
        }

        String runLimpio = run.trim().toUpperCase().replace(".", "").replace("-", "");

        // Validar formato básico
        if (!runLimpio.matches(RUN_REGEX)) {
            return false;
        }

        // Validar largo (7-9 caracteres sin puntos/guion)
        if (runLimpio.length() < 7 || runLimpio.length() > 9) {
            return false;
        }

        // Algoritmo módulo 11 para validar dígito verificador
        return validarDigitoVerificador(runLimpio);
    }

    private static boolean validarDigitoVerificador(String run) {
        String cuerpo = run.substring(0, run.length() - 1);
        String dvIngresado = run.substring(run.length() - 1);

        int suma = 0;
        int multiplicador = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }

        int resto = suma % 11;
        int dvCalculado = 11 - resto;

        String dvEsperado;
        if (dvCalculado == 11) dvEsperado = "0";
        else if (dvCalculado == 10) dvEsperado = "K";
        else dvEsperado = String.valueOf(dvCalculado);

        return dvEsperado.equals(dvIngresado);
    }
}