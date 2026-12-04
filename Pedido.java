import java.time.LocalDate;

/**
 * Pedido fechado de um cliente (RN-03).
 * A data é gravada automaticamente com a data atual (RF-06).
 */
public class Pedido {

    private final String descricao;
    private final double valor;
    private final LocalDate data;

    // Construtor usado no cadastro normal: data = hoje
    public Pedido(String descricao, double valor) {
        this(descricao, valor, LocalDate.now());
    }

    // Construtor usado só para os dados fictícios (datas antigas)
    public Pedido(String descricao, double valor, LocalDate data) {
        if (descricao == null || descricao.isBlank())
            throw new IllegalArgumentException("Descrição do pedido é obrigatória");
        if (valor <= 0)
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        this.descricao = descricao.trim();
        this.valor = valor;
        this.data = data;
    }

    public String getDescricao() { return descricao; }
    public double getValor()     { return valor; }
    public LocalDate getData()   { return data; }

    @Override
    public String toString() {
        return String.format("%-28s R$ %9.2f   %s", descricao, valor, data);
    }
}
