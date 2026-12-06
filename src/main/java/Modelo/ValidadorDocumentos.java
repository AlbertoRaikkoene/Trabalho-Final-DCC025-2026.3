package Modelo;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
public final class ValidadorDocumentos {

    private static final int[] PESOS_CPF_1  = {10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CPF_2  = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private ValidadorDocumentos() {}

    public static boolean validarCPF(String cpf) {
        String d = somenteDigitos(cpf);
        if (d == null || d.length() != 11 || todosIguais(d)) {
            return false;
        }
        return d.charAt(9) - '0' == calcularDigito(d, 9, PESOS_CPF_1)
                && d.charAt(10) - '0' == calcularDigito(d, 10, PESOS_CPF_2);
    }

    public static boolean validarCNPJ(String cnpj) {
        String d = somenteDigitos(cnpj);
        if (d == null || d.length() != 14 || todosIguais(d)) {
            return false;
        }
        return d.charAt(12) - '0' == calcularDigito(d, 12, PESOS_CNPJ_1)
                && d.charAt(13) - '0' == calcularDigito(d, 13, PESOS_CNPJ_2);
    }

    public static String somenteDigitos(String documento) {
        if (documento == null) {
            return null;
        }
        String limpo = documento.replaceAll("[.\\-/\\s]", "");
        return limpo.matches("[0-9]+") ? limpo : null;
    }

    private static int calcularDigito(String digitos, int quantidade, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (digitos.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static boolean todosIguais(String d) {
        for (int i = 1; i < d.length(); i++) {
            if (d.charAt(i) != d.charAt(0)) {
                return false;
            }
        }
        return true;
    }
}
