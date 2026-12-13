package almoxarifado.modelo;

public class Entrada extends Movimentacao {
    public Entrada(Material material, int quantidade) {
        super(material, quantidade);
    }

    @Override
    protected void aplicar() {
        getMaterial().adicionar(getQuantidade());
    }

    @Override
    public String getTipo() {
        return "Entrada";
    }
}
