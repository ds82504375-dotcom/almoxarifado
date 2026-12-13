package almoxarifado.modelo;

public class Saida extends Movimentacao {
    public Saida(Material material, int quantidade) {
        super(material, quantidade);
    }

    @Override
    protected void aplicar() {
        getMaterial().retirar(getQuantidade());
    }

    @Override
    public String getTipo() {
        return "Saída";
    }
}
