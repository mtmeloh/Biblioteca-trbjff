package br.com.biblioteca.domain;

public final class DocumentoFiscal {

    private DocumentoFiscal() {
    }

    public static boolean cpfValido(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}") || repetido(cpf)) {
            return false;
        }

        int primeiro = calcularDigito(cpf.substring(0, 9), new int[]{10, 9, 8, 7, 6, 5, 4, 3, 2});
        int segundo = calcularDigito(cpf.substring(0, 9) + primeiro, new int[]{11, 10, 9, 8, 7, 6, 5, 4, 3, 2});
        return cpf.endsWith("" + primeiro + segundo);
    }

    public static boolean cnpjValido(String cnpj) {
        if (cnpj == null || !cnpj.matches("\\d{14}") || repetido(cnpj)) {
            return false;
        }

        int primeiro = calcularDigito(cnpj.substring(0, 12),
                new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
        int segundo = calcularDigito(cnpj.substring(0, 12) + primeiro,
                new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
        return cnpj.endsWith("" + primeiro + segundo);
    }

    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += Character.digit(base.charAt(i), 10) * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static boolean repetido(String documento) {
        return documento.chars().distinct().count() == 1;
    }
}
