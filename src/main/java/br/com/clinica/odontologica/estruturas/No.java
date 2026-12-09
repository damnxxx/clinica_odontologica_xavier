package br.com.clinica.odontologica.estruturas;

/** Nó encadeado compartilhado pelas estruturas lineares do projeto. */
final class No<T> {
    final T valor;
    No<T> proximo;

    No(T valor) { this.valor = valor; }
}
