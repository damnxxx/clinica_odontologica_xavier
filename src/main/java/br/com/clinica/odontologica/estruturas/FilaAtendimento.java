package br.com.clinica.odontologica.estruturas;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Fila encadeada FIFO (First In, First Out).
 * As referências para início e fim permitem enfileirar e desenfileirar em O(1).
 */
public class FilaAtendimento<T> {
    private No<T> inicio;
    private No<T> fim;
    private int tamanho;

    public void enfileirar(T valor) {
        if (valor == null) throw new IllegalArgumentException("Não é permitido inserir valor nulo.");
        No<T> novo = new No<>(valor);
        if (fim == null) inicio = novo;
        else fim.proximo = novo;
        fim = novo;
        tamanho++;
    }

    public Optional<T> desenfileirar() {
        if (inicio == null) return Optional.empty();
        T valor = inicio.valor;
        inicio = inicio.proximo;
        tamanho--;
        if (inicio == null) fim = null;
        return Optional.of(valor);
    }

    public Optional<T> consultarProximo() {
        return inicio == null ? Optional.empty() : Optional.of(inicio.valor);
    }

    public boolean estaVazia() { return inicio == null; }
    public int tamanho() { return tamanho; }

    /** Cópia dos elementos na ordem de atendimento, sem expor os nós internos. */
    public List<T> listar() {
        List<T> elementos = new ArrayList<>(tamanho);
        for (No<T> atual = inicio; atual != null; atual = atual.proximo) elementos.add(atual.valor);
        return List.copyOf(elementos);
    }
}
