package br.com.clinica.odontologica.estruturas;

import br.com.clinica.odontologica.dto.ClienteResponse;
import java.util.ArrayList;
import java.util.List;
import java.text.Normalizer;
import java.util.Locale;

/** Merge Sort manual, estável, para ordenar pacientes pelo nome (sem sort nativo). */
public final class MergeSortClientes {
    private MergeSortClientes() { }

    public static List<ClienteResponse> ordenarPorNome(List<ClienteResponse> clientes) {
        if (clientes == null) throw new IllegalArgumentException("A lista não pode ser nula.");
        List<ClienteResponse> resultado = new ArrayList<>(clientes);
        if (resultado.size() < 2) return resultado;
        List<ClienteResponse> auxiliar = new ArrayList<>(resultado);
        ordenar(resultado, auxiliar, 0, resultado.size() - 1);
        return resultado;
    }

    private static void ordenar(List<ClienteResponse> dados, List<ClienteResponse> auxiliar,
                                int inicio, int fim) {
        if (inicio >= fim) return;
        int meio = inicio + (fim - inicio) / 2;
        ordenar(dados, auxiliar, inicio, meio);
        ordenar(dados, auxiliar, meio + 1, fim);
        intercalar(dados, auxiliar, inicio, meio, fim);
    }

    private static void intercalar(List<ClienteResponse> dados, List<ClienteResponse> auxiliar,
                                   int inicio, int meio, int fim) {
        for (int i = inicio; i <= fim; i++) auxiliar.set(i, dados.get(i));
        int esquerda = inicio, direita = meio + 1, destino = inicio;

        while (esquerda <= meio && direita <= fim) {
            String nomeEsquerda = normalizarNome(dadosNome(auxiliar.get(esquerda)));
            String nomeDireita = normalizarNome(dadosNome(auxiliar.get(direita)));
            if (nomeEsquerda.compareToIgnoreCase(nomeDireita) <= 0) {
                dados.set(destino++, auxiliar.get(esquerda++));
            } else {
                dados.set(destino++, auxiliar.get(direita++));
            }
        }
        while (esquerda <= meio) dados.set(destino++, auxiliar.get(esquerda++));
        while (direita <= fim) dados.set(destino++, auxiliar.get(direita++));
    }

    private static String dadosNome(ClienteResponse cliente) {
        return cliente.nome() == null ? "" : cliente.nome();
    }

    private static String normalizarNome(String nome) {
        return Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
