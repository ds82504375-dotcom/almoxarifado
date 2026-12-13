package almoxarifado.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Classe abstrata para qualquer movimentação do histórico. */
public abstract class Movimentacao {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final Material material;
    private final int quantidade;
    private final String dataHora;
    private int saldo;

    protected Movimentacao(Material material, int quantidade) {
        this.material = material;
        this.quantidade = quantidade;
        this.dataHora = LocalDateTime.now().format(FORMATO);
    }

    /** Altera o estoque e guarda o saldo resultante. */
    public void executar() {
        aplicar();
        saldo = material.getQuantidade();
    }

    // POLIMORFISMO: entrada soma, saída subtrai
    protected abstract void aplicar();

    public abstract String getTipo();

    public Material getMaterial() { return material; }
    public int getQuantidade() { return quantidade; }
    public String getDataHora() { return dataHora; }
    public int getSaldo() { return saldo; }
}
