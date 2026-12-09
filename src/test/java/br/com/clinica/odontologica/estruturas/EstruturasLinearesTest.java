package br.com.clinica.odontologica.estruturas;

import br.com.clinica.odontologica.dto.ClienteResponse;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class EstruturasLinearesTest {
    @Test
    void filaRespeitaFifoInclusiveAposEsvaziar() {
        FilaAtendimento<String> fila = new FilaAtendimento<>();
        assertTrue(fila.desenfileirar().isEmpty());
        fila.enfileirar("Lucas");
        fila.enfileirar("Adriana");
        fila.enfileirar("Carlos");
        assertEquals(List.of("Lucas", "Adriana", "Carlos"), fila.listar());
        assertEquals("Lucas", fila.desenfileirar().orElseThrow());
        assertEquals("Adriana", fila.desenfileirar().orElseThrow());
        assertEquals("Carlos", fila.desenfileirar().orElseThrow());
        assertTrue(fila.estaVazia());
        fila.enfileirar("Linda");
        assertEquals("Linda", fila.desenfileirar().orElseThrow());
    }

    @Test
    void pilhaRespeitaLifo() {
        PilhaAcoes<String> pilha = new PilhaAcoes<>();
        assertTrue(pilha.desempilhar().isEmpty());
        pilha.empilhar("Alterar telefone");
        pilha.empilhar("Alterar endereço");
        assertEquals("Alterar endereço", pilha.consultarTopo().orElseThrow());
        assertEquals("Alterar endereço", pilha.desempilhar().orElseThrow());
        assertEquals("Alterar telefone", pilha.desempilhar().orElseThrow());
        assertTrue(pilha.estaVazia());
    }

    @Test
    void mergeSortOrdenaSemModificarListaOriginal() {
        List<ClienteResponse> original = List.of(cliente("Carlos"), cliente("Érico"), cliente("adriana"), cliente("Álvaro"));
        List<ClienteResponse> ordenados = MergeSortClientes.ordenarPorNome(original);
        assertEquals(List.of("adriana", "Álvaro", "Carlos", "Érico"),
                ordenados.stream().map(ClienteResponse::nome).toList());
        assertEquals(List.of("Carlos", "Érico", "adriana", "Álvaro"),
                original.stream().map(ClienteResponse::nome).toList());
    }

    private ClienteResponse cliente(String nome) {
        return new ClienteResponse(UUID.randomUUID(), nome, "00000000000", "teste@example.com",
                "11999999999", null, null, List.of());
    }
}
