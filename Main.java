import java.util.List;

public class Main extends Console {

    private static final CRM crm = new CRM("CRM WhatsApp");

    public static void main(String[] args) {
        int op = -1;
        do {
            System.out.println("\n===== " + crm.getNome() + " =====");
            System.out.println("Clientes cadastrados: " + crm.getClientes().size());
            System.out.println("1 - Cadastrar cliente");
            System.out.println("2 - Associar etiqueta a cliente");
            System.out.println("3 - Registrar pedido fechado");
            System.out.println("4 - Pedidos fechados por cliente");
            System.out.println("5 - Atividade dos clientes (dias de inatividade)");
            System.out.println("6 - Follow-up (clientes com mais de 30 dias)");
            System.out.println("7 - Listar clientes");
            System.out.println("0 - Sair");
            op = lerInt("Escolha: ");

            try {
                switch (op) {
                    case 1 -> cadastrarCliente();
                    case 2 -> associarEtiqueta();
                    case 3 -> registrarPedido();
                    case 4 -> pedidosPorCliente();
                    case 5 -> atividadeClientes();
                    case 6 -> followUp();
                    case 7 -> listarClientes();
                    case 0 -> System.out.println("Até logo!");
                    default -> System.out.println("Opção inválida!");
                }
            } catch (Exception e) {
                System.out.println("⚠️  " + e.getMessage());
            }
        } while (op != 0);
    }

    // ──────────────────────────────────────────────
    private static void cadastrarCliente() {
        String nome     = lerTexto("Nome: ");
        String telefone = lerTexto("Telefone (com DDD): ");
        Cliente c = crm.cadastrarCliente(nome, telefone);
        System.out.println("✅ Cliente cadastrado: " + c);
    }

    // ──────────────────────────────────────────────
    private static void associarEtiqueta() {
        int id = lerInt("ID do cliente: ");
        String etiqueta = lerTexto("Etiqueta: ");
        Cliente c = crm.associarEtiqueta(id, etiqueta);
        System.out.println("✅ Etiqueta \"" + etiqueta.trim() + "\" associada a " + c.getNome());
        System.out.println("   Etiquetas: " + c.getEtiquetas());
    }

    // ──────────────────────────────────────────────
    private static void registrarPedido() {
        int id = lerInt("ID do cliente: ");
        crm.buscarCliente(id);                       // falha cedo se o ID não existe
        String descricao = lerTexto("Descrição do serviço: ");
        double valor = lerDouble("Valor (R$): ");
        Pedido p = crm.registrarPedido(id, descricao, valor);
        System.out.println("✅ Pedido registrado em " + p.getData() + ": " + p.getDescricao()
                + " — R$ " + String.format("%.2f", p.getValor()));
    }

    // ──────────────────────────────────────────────
    private static void pedidosPorCliente() {
        System.out.println("\n--- PEDIDOS FECHADOS POR CLIENTE ---");
        for (Cliente c : crm.getClientes()) {
            System.out.println(c);
            if (c.getPedidos().isEmpty()) {
                System.out.println("     (nenhum pedido fechado)");
            } else {
                for (Pedido p : c.getPedidos()) System.out.println("     " + p);
            }
        }
    }

    // ──────────────────────────────────────────────
    private static void atividadeClientes() {
        System.out.println("\n--- ATIVIDADE (mais inativo primeiro) ---");
        System.out.printf("%-4s %-22s %-12s %s%n", "ID", "Nome", "Últ. ativ.", "Dias inativo");
        for (Cliente c : crm.clientesPorInatividade()) {
            System.out.printf("%-4d %-22s %-12s %d%n",
                    c.getId(), c.getNome(), c.getUltimaAtividade(), c.diasInativo());
        }
    }

    // ──────────────────────────────────────────────
    private static void followUp() {
        List<Cliente> inativos = crm.clientesInativos();
        System.out.println("\n--- FOLLOW-UP ---");
        System.out.println("Clientes com mais de 30 dias de inatividade: " + inativos.size());

        int enviados = 0;
        for (Cliente c : inativos) {
            if (c.precisaFollowUp()) {
                System.out.println("📨 Para " + c.getNome() + " " + c.getTelefone() + ":");
                System.out.println("   \"" + crm.montarMensagem(c) + "\"");
                crm.simularEnvio(c);
                enviados++;
            } else {
                System.out.println("   (" + c.getNome() + " já recebeu follow-up)");
            }
        }
        System.out.println("Mensagens simuladas enviadas agora: " + enviados);
    }

    // ──────────────────────────────────────────────
    private static void listarClientes() {
        if (crm.getClientes().isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        System.out.println("\n--- CLIENTES ---");
        for (Cliente c : crm.getClientes()) {
            System.out.println(c + " " + c.getEtiquetas());
        }
    }
}
