package almoxarifado.modelo;

/** HERANÇA: material crítico não pode faltar, então avisa antes (margem de 50%). */
public class MaterialCritico extends Material {
    public MaterialCritico(int id, String nome, String unidade, int quantidade, int estoqueMinimo) {
        super(id, nome, unidade, quantidade, estoqueMinimo);
    }

    @Override
    public boolean precisaReposicao() {
        return getQuantidade() <= getEstoqueMinimo() * 1.5;
    }

    @Override
    public String getTipo() {
        return "Crítico";
    }
}
