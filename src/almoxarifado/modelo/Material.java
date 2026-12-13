package almoxarifado.modelo;

/** Classe base (abstrata): reúne o que todo material tem em comum. */
public abstract class Material {
    public static final int LIMITE = 1_000_000;

    // ENCAPSULAMENTO: ninguém de fora altera estes atributos diretamente
    private final int id;
    private final String nome;
    private final String unidade;
    private final int estoqueMinimo;
    private int quantidade;

    // CONSTRUTOR: o objeto já nasce com dados válidos
    protected Material(int id, String nome, String unidade, int quantidade, int estoqueMinimo) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do material.");
        }
        if (unidade == null || unidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a unidade de medida.");
        }
        if (quantidade < 0 || quantidade > LIMITE || estoqueMinimo < 0 || estoqueMinimo > LIMITE) {
            throw new IllegalArgumentException("Quantidades devem estar entre 0 e " + LIMITE + ".");
        }
        this.id = id;
        this.nome = nome.trim();
        this.unidade = unidade.trim();
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
    }

    // MÉTODOS com VALIDAÇÃO: única forma de mudar a quantidade
    public void adicionar(int valor) {
        validarPositivo(valor);
        if (valor > LIMITE - quantidade) {
            throw new IllegalArgumentException("O estoque não pode passar de " + LIMITE + ".");
        }
        quantidade += valor;
    }

    public void retirar(int valor) {
        validarPositivo(valor);
        if (valor > quantidade) {
            throw new IllegalArgumentException("Estoque insuficiente. Disponível: " + quantidade + ".");
        }
        quantidade -= valor;
    }

    private void validarPositivo(int valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
    }

    // REGRA DE NEGÓCIO: cada tipo de material define a sua (POLIMORFISMO)
    public abstract boolean precisaReposicao();

    public abstract String getTipo();

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getUnidade() { return unidade; }
    public int getQuantidade() { return quantidade; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
}
