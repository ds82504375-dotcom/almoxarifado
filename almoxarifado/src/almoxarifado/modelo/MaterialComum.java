package almoxarifado.modelo;

/** HERANÇA: material comum é reposto quando chega ao estoque mínimo. */
public class MaterialComum extends Material {
    public MaterialComum(int id, String nome, String unidade, int quantidade, int estoqueMinimo) {
        super(id, nome, unidade, quantidade, estoqueMinimo);
    }

    @Override
    public boolean precisaReposicao() {
        return getQuantidade() <= getEstoqueMinimo();
    }

    @Override
    public String getTipo() {
        return "Comum";
    }
}
