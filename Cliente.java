import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Cliente {

    private final int id;
    private final String nome;
    private final String telefone;
    private final List<String> etiquetas = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private LocalDate ultimaAtividade;
    private LocalDate ultimoFollowUp;          // null = nunca recebeu (RT-02)

    public Cliente(int id, String nome, String telefone, LocalDate ultimaAtividade) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome é obrigatório");
        if (telefone == null || telefone.isBlank())
            throw new IllegalArgumentException("Telefone é obrigatório");
        this.id = id;
        this.nome = nome.trim();
        this.telefone = telefone.trim();
        this.ultimaAtividade = ultimaAtividade;   // RN-06
    }

    public int getId()                      { return id; }
    public String getNome()                 { return nome; }
    public String getTelefone()             { return telefone; }
    public List<String> getEtiquetas()      { return etiquetas; }
    public List<Pedido> getPedidos()        { return pedidos; }
    public LocalDate getUltimaAtividade()   { return ultimaAtividade; }
    public LocalDate getUltimoFollowUp()    { return ultimoFollowUp; }

    // RF-03 / RF-04 / RN-04: etiqueta sem repetição
    public void adicionarEtiqueta(String etiqueta) {
        if (etiqueta == null || etiqueta.isBlank())
            throw new IllegalArgumentException("Etiqueta é obrigatória");
        String e = etiqueta.trim();
        for (String existente : etiquetas) {
            if (existente.equalsIgnoreCase(e))
                throw new IllegalStateException(
                        nome + " já possui a etiqueta \"" + existente + "\"");
        }
        etiquetas.add(e);
    }

    // RF-05: o pedido também conta como atividade do cliente
    public void adicionarPedido(Pedido p) {
        if (p == null) throw new IllegalArgumentException("Pedido obrigatório");
        pedidos.add(p);
        if (p.getData().isAfter(ultimaAtividade)) ultimaAtividade = p.getData();
    }

    // RN-05: inatividade = hoje - última atividade (RNF-03)
    public long diasInativo() {
        return ChronoUnit.DAYS.between(ultimaAtividade, LocalDate.now());
    }

    // RN-07: follow-up quando passa de 30 dias (31 ou mais)
    // RT-02: e só se ainda não recebeu follow-up depois da última atividade
    public boolean precisaFollowUp() {
        if (diasInativo() <= 30) return false;
        return ultimoFollowUp == null || ultimoFollowUp.isBefore(ultimaAtividade);
    }

    public boolean emFollowUp() {
        return diasInativo() > 30;
    }

    public void registrarFollowUp() {
        ultimoFollowUp = LocalDate.now();
    }

    @Override
    public String toString() {
        return String.format("#%d  %-22s %-18s", id, nome, telefone);
    }
}
