package br.com.clinica.odontologica.estruturas;

import br.com.clinica.odontologica.dto.ClienteResponse;
import br.com.clinica.odontologica.service.ClienteService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Demonstração opcional no terminal. Execute a aplicação com
 * --app.demo-estruturas.enabled=true para ativá-la.
 */
@Component
@ConditionalOnProperty(name = "app.demo-estruturas.enabled", havingValue = "true")
public class DemonstracaoEstruturasRunner implements ApplicationRunner {
    private final ClienteService clienteService;

    public DemonstracaoEstruturasRunner(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("\n========== CLÍNICA ODONTOLÓGICA XAVIER ==========");
        demonstrarFila();
        demonstrarPilha();
        demonstrarMergeSort();
        System.out.println("========== FIM DA DEMONSTRAÇÃO ==================\n");
    }

    private void demonstrarFila() {
        System.out.println("\n--- FILA DE ATENDIMENTO (FIFO) ---");
        List<ClienteResponse> pacientes = clienteService.listarSemOrdenacao();
        FilaAtendimento<String> fila = new FilaAtendimento<>();
        if (pacientes.isEmpty()) {
            System.out.println("Nenhum paciente cadastrado. Cadastre pacientes para demonstrar a fila.");
            return;
        }
        for (ClienteResponse paciente : pacientes) {
            fila.enfileirar(paciente.nome());
            System.out.println("Entrou na fila: " + paciente.nome());
        }
        System.out.println("Fila atual: " + String.join(" -> ", fila.listar()));
        System.out.println("Chamando próximo: " + fila.desenfileirar().orElse("fila vazia"));
        System.out.println("Fila restante: " + String.join(" -> ", fila.listar()));
    }

    private void demonstrarPilha() {
        System.out.println("\n--- PILHA DE AÇÕES (LIFO) ---");
        PilhaAcoes<String> pilha = new PilhaAcoes<>();
        pilha.empilhar("Alteração do telefone do paciente");
        System.out.println("Ação registrada: Alteração do telefone");
        pilha.empilhar("Alteração do endereço do paciente");
        System.out.println("Ação registrada: Alteração do endereço");
        System.out.println("Pilha (topo primeiro): " + String.join(" -> ", pilha.listarDoTopo()));
        System.out.println("Desfazendo última ação: " + pilha.desempilhar().orElse("pilha vazia"));
        System.out.println("Pilha restante: " + String.join(" -> ", pilha.listarDoTopo()));
        System.out.println("Demonstração LIFO da estrutura; não altera registros do banco.");
    }

    private void demonstrarMergeSort() {
        System.out.println("\n--- MERGE SORT DE PACIENTES ---");
        List<ClienteResponse> recuperados = clienteService.listarSemOrdenacao();
        if (recuperados.isEmpty()) {
            System.out.println("Nenhum paciente cadastrado para ordenar.");
            return;
        }
        System.out.println("Ordem recebida do banco (sem ORDER BY):");
        recuperados.forEach(p -> System.out.println(" - " + p.nome()));
        List<ClienteResponse> ordenados = MergeSortClientes.ordenarPorNome(recuperados);
        System.out.println("Ordem após Merge Sort:");
        ordenados.forEach(p -> System.out.println(" - " + p.nome()));
    }
}
