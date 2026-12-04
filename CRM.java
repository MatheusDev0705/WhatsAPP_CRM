import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe de domínio do CRM (mesmo papel da classe Estacionamento).
 * Não faz leitura de teclado: quem conversa com o usuário é o Main.
 */
public class CRM {

    private final String nome;
    private final List<Cliente> clientes = new ArrayList<>();
    private int proximoId = 1;

    public CRM(String nome) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome é obrigatório");
        this.nome = nome;
        carregarDadosFake();                       // RF-13
    }

    public String getNome()              { return nome; }
    public List<Cliente> getClientes()   { return clientes; }

    // ──────────────────────────────────────────────
    private void carregarDadosFake() {
        LocalDate hoje = LocalDate.now();

        Cliente c1 = cadastrar("Ana Souza", "(21) 99111-0001", hoje.minusDays(45));
        c1.adicionarEtiqueta("VIP");
        c1.adicionarPedido(new Pedido("Plano mensal de tráfego", 1500.00, hoje.minusDays(45)));

        Cliente c2 = cadastrar("Bruno Lima", "(21) 99111-0002", hoje.minusDays(12));
        c2.adicionarEtiqueta("Novo");
        c2.adicionarPedido(new Pedido("Criação de site", 2800.00, hoje.minusDays(12)));

        Cliente c3 = cadastrar("Carla Mendes", "(21) 99111-0003", hoje.minusDays(78));
        c3.adicionarEtiqueta("Recorrente");
        c3.adicionarEtiqueta("Indicação");
        c3.adicionarPedido(new Pedido("Configuração de CRM", 950.50, hoje.minusDays(95)));
        c3.adicionarPedido(new Pedido("Suporte mensal", 300.00, hoje.minusDays(78)));

        Cliente c4 = cadastrar("Diego Rocha", "(21) 99111-0004", hoje.minusDays(31));
        c4.adicionarPedido(new Pedido("Landing page", 1200.00, hoje.minusDays(31)));

        Cliente c5 = cadastrar("Elisa Prado", "(21) 99111-0005", hoje.minusDays(30));
        c5.adicionarEtiqueta("VIP");
        c5.adicionarPedido(new Pedido("Gestão de redes sociais", 1800.00, hoje.minusDays(30)));

        cadastrar("Fábio Nunes", "(21) 99111-0006", hoje.minusDays(5));
    }

    // ──────────────────────────────────────────────
    // Método interno: cria o cliente com data de atividade informada
    private Cliente cadastrar(String nomeCliente, String telefone, LocalDate atividade) {
        Cliente c = new Cliente(proximoId++, nomeCliente, telefone, atividade);
        clientes.add(c);
        return c;
    }

    // RF-01 / RN-01 / RN-06 / RT-01 / RT-05
    public Cliente cadastrarCliente(String nomeCliente, String telefone) {
        if (nomeCliente == null || nomeCliente.isBlank())
            throw new IllegalArgumentException("Nome é obrigatório");
        if (telefone == null || telefone.isBlank())
            throw new IllegalArgumentException("Telefone é obrigatório");

        String digitos = somenteDigitos(telefone);
        if (digitos.length() < 10 || digitos.length() > 13)
            throw new IllegalArgumentException("Telefone inválido (informe DDD + número)");

        // RT-01: telefone único
        for (Cliente c : clientes) {
            if (somenteDigitos(c.getTelefone()).equals(digitos))
                throw new IllegalStateException(
                        "Telefone já cadastrado para " + c.getNome() + " (#" + c.getId() + ")");
        }
        return cadastrar(nomeCliente, telefone, LocalDate.now());
    }

    private String somenteDigitos(String texto) {
        return texto.replaceAll("[^0-9]", "");
    }

    // ──────────────────────────────────────────────
    public Cliente buscarCliente(int id) {
        for (Cliente c : clientes) {
            if (c.getId() == id) return c;
        }
        throw new IllegalArgumentException("Cliente não encontrado (ID inválido)");
    }

    // RF-03 / RF-04
    public Cliente associarEtiqueta(int id, String etiqueta) {
        Cliente c = buscarCliente(id);
        c.adicionarEtiqueta(etiqueta);
        return c;
    }

    // RF-05 / RF-06 / RN-02 / RN-03
    public Pedido registrarPedido(int id, String descricao, double valor) {
        Cliente c = buscarCliente(id);              // RN-02
        Pedido p = new Pedido(descricao, valor);    // valida e grava data de hoje
        c.adicionarPedido(p);
        return p;
    }

    // ──────────────────────────────────────────────
    // RF-08 / RF-09 / RN-08: do mais inativo para o menos inativo
    public List<Cliente> clientesPorInatividade() {
        List<Cliente> lista = new ArrayList<>(clientes);
        lista.sort((a, b) -> Long.compare(b.diasInativo(), a.diasInativo()));
        return lista;
    }

    // RF-10 / RN-07: todos os clientes com mais de 30 dias
    public List<Cliente> clientesInativos() {
        List<Cliente> lista = new ArrayList<>();
        for (Cliente c : clientesPorInatividade()) {
            if (c.emFollowUp()) lista.add(c);
        }
        return lista;
    }

    // RF-11: mensagem personalizada
    public String montarMensagem(Cliente c) {
        return "Olá, " + c.getNome() + "! Notamos que faz " + c.diasInativo()
                + " dias desde nosso último contato. Podemos ajudar com algo novo?";
    }

    // RF-12 / RT-02: simula o envio e marca a data do follow-up
    public void simularEnvio(Cliente c) {
        c.registrarFollowUp();
    }
}
