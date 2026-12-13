package almoxarifado.servico;

import almoxarifado.modelo.*;
import java.util.ArrayList;
import java.util.List;

/** Guarda os materiais e o histórico. Os dados ficam em memória. */
public class Almoxarifado {
    private final List<Material> materiais = new ArrayList<>();
    private final List<Movimentacao> historico = new ArrayList<>();

    public synchronized Material cadastrar(String nome, String unidade, int quantidade,
                                           int minimo, boolean critico) {
        for (Material m : materiais) {
            if (nome != null && m.getNome().equalsIgnoreCase(nome.trim())) {
                throw new IllegalArgumentException("Já existe um material com esse nome.");
            }
        }
        int id = materiais.size() + 1;
        Material novo = critico
                ? new MaterialCritico(id, nome, unidade, quantidade, minimo)
                : new MaterialComum(id, nome, unidade, quantidade, minimo);
        materiais.add(novo);
        return novo;
    }

    public synchronized List<Material> consultar(String busca) {
        List<Material> resultado = new ArrayList<>();
        for (Material m : materiais) {
            if (m.getNome().toLowerCase().contains(busca.trim().toLowerCase())) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    public synchronized List<Material> estoqueBaixo() {
        List<Material> resultado = new ArrayList<>();
        for (Material m : materiais) {
            if (m.precisaReposicao()) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    public synchronized void registrarEntrada(int id, int quantidade) {
        registrar(new Entrada(buscarPorId(id), quantidade));
    }

    public synchronized void registrarSaida(int id, int quantidade) {
        registrar(new Saida(buscarPorId(id), quantidade));
    }

    private void registrar(Movimentacao movimentacao) {
        movimentacao.executar();          // se for inválida, lança erro aqui
        historico.add(0, movimentacao);   // só entra no histórico se deu certo
    }

    private Material buscarPorId(int id) {
        for (Material m : materiais) {
            if (m.getId() == id) {
                return m;
            }
        }
        throw new IllegalArgumentException("Material não encontrado.");
    }

    public synchronized List<Movimentacao> getHistorico() {
        return new ArrayList<>(historico);
    }
}
