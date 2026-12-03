package br.com.biblioteca.api;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class Paginacao {

    private static final int TAMANHO_MAXIMO = 100;

    private Paginacao() {
    }

    public static Pageable criar(
            int pagina,
            int tamanho,
            String ordenacao,
            String campoPadrao,
            Set<String> camposPermitidos) {
        if (pagina < 0) {
            throw new IllegalArgumentException("Página não pode ser negativa");
        }
        if (tamanho < 1 || tamanho > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("Tamanho da página deve estar entre 1 e 100");
        }

        String[] partes = ordenacao == null || ordenacao.isBlank()
                ? new String[]{campoPadrao, "asc"}
                : ordenacao.split(",", -1);
        if (partes.length > 2 || partes[0].isBlank()) {
            throw new IllegalArgumentException("Ordenação deve usar o formato campo,direção");
        }
        String campo = partes[0].trim();
        if (!camposPermitidos.contains(campo)) {
            throw new IllegalArgumentException("Campo de ordenação não permitido: " + campo);
        }
        Sort.Direction direcao = partes.length == 1
                ? Sort.Direction.ASC
                : Sort.Direction.fromString(partes[1].trim());
        Sort sort = Sort.by(direcao, campo);
        if (!campo.equals("id")) {
            sort = sort.and(Sort.by(Sort.Direction.ASC, "id"));
        }
        return PageRequest.of(pagina, tamanho, sort);
    }
}
