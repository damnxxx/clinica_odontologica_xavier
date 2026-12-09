package br.com.clinica.odontologica.estruturas;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pilha encadeada LIFO (Last In, First Out).
 * Empilhar, desempilhar e consultar o topo são operações O(1).
 */
public class PilhaAcoes<T> {
    private No<T> topo;
    private int tamanho;

    public void empilhar(T acao) {
        if (acao == null) throw new IllegalArgumentException("Não é permitido empilhar valor nulo.");
        No<T> novo = new No<>(acao);
        novo.proximo = topo;
        topo = novo;
        tamanho++;
    }

    public Optional<T> desempilhar() {
        if (topo == null) return Optional.empty();
        T acao = topo.valor;
        topo = topo.proximo;
        tamanho--;
        return Optional.of(acao);
    }

    public Optional<T> consultarTopo() {
        return topo == null ? Optional.empty() : Optional.of(topo.valor);
    }

    public boolean estaVazia() { return topo == null; }
    public int tamanho() { return tamanho; }

    /** Cópia das ações da mais recente para a mais antiga. */
    public List<T> listarDoTopo() {
        List<T> acoes = new ArrayList<>(tamanho);
        for (No<T> atual = topo; atual != null; atual = atual.proximo) acoes.add(atual.valor);
        return List.copyOf(acoes);
    }
}
