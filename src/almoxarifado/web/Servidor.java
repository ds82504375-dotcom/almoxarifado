package almoxarifado.web;

import almoxarifado.modelo.Material;
import almoxarifado.modelo.Movimentacao;
import almoxarifado.servico.Almoxarifado;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** API HTTP: recebe os pedidos da tela e chama o Almoxarifado. */
public class Servidor {
    private final Almoxarifado almoxarifado;

    public Servidor(Almoxarifado almoxarifado) {
        this.almoxarifado = almoxarifado;
    }

    public void iniciar(int porta) throws IOException {
        HttpServer http = HttpServer.create(new InetSocketAddress("localhost", porta), 0);
        http.createContext("/api/", this::api);
        http.createContext("/", this::arquivos);
        http.start();
        System.out.println("Sistema no ar: http://localhost:" + porta);
    }

    private void api(HttpExchange troca) throws IOException {
        String rota = troca.getRequestMethod() + " " + troca.getRequestURI().getPath();
        try {
            switch (rota) {
                case "GET /api/materiais": {
                    Map<String, String> p = parametros(troca.getRequestURI().getRawQuery());
                    json(troca, 200, materiais(almoxarifado.consultar(p.getOrDefault("busca", ""))));
                    break;
                }
                case "GET /api/estoque-baixo":
                    json(troca, 200, materiais(almoxarifado.estoqueBaixo()));
                    break;
                case "GET /api/historico":
                    json(troca, 200, historico(almoxarifado.getHistorico()));
                    break;
                case "POST /api/materiais": {
                    Map<String, String> p = corpo(troca);
                    almoxarifado.cadastrar(p.get("nome"), p.get("unidade"),
                            inteiro(p, "quantidade"), inteiro(p, "minimo"),
                            "critico".equals(p.get("tipo")));
                    json(troca, 201, "{}");
                    break;
                }
                case "POST /api/entradas": {
                    Map<String, String> p = corpo(troca);
                    almoxarifado.registrarEntrada(inteiro(p, "id"), inteiro(p, "quantidade"));
                    json(troca, 201, "{}");
                    break;
                }
                case "POST /api/saidas": {
                    Map<String, String> p = corpo(troca);
                    almoxarifado.registrarSaida(inteiro(p, "id"), inteiro(p, "quantidade"));
                    json(troca, 201, "{}");
                    break;
                }
                default:
                    json(troca, 404, "{\"erro\":\"Rota não encontrada.\"}");
            }
        } catch (IllegalArgumentException e) {
            json(troca, 400, "{\"erro\":" + texto(e.getMessage()) + "}");
        }
    }

    private void arquivos(HttpExchange troca) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        String nome;
        String tipo;
        switch (caminho) {
            case "/":          nome = "index.html"; tipo = "text/html"; break;
            case "/style.css": nome = "style.css";  tipo = "text/css"; break;
            case "/app.js":    nome = "app.js";     tipo = "text/javascript"; break;
            default:
                responder(troca, 404, "text/plain", "Não encontrado".getBytes(StandardCharsets.UTF_8));
                return;
        }
        Path arquivo = Paths.get("frontend", nome);
        responder(troca, 200, tipo, Files.readAllBytes(arquivo));
    }

    private static Map<String, String> corpo(HttpExchange troca) throws IOException {
        byte[] dados = troca.getRequestBody().readAllBytes();
        return parametros(new String(dados, StandardCharsets.UTF_8));
    }

    private static Map<String, String> parametros(String dados) {
        Map<String, String> mapa = new HashMap<>();
        if (dados == null) return mapa;
        for (String par : dados.split("&")) {
            String[] kv = par.split("=", 2);
            if (kv.length == 2) {
                mapa.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                         URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return mapa;
    }

    private static int inteiro(Map<String, String> p, String campo) {
        try {
            return Integer.parseInt(p.getOrDefault(campo, "").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um número inteiro válido em: " + campo + ".");
        }
    }

    private static String materiais(List<Material> lista) {
        List<String> itens = new ArrayList<>();
        for (Material m : lista) {
            itens.add("{\"id\":" + m.getId()
                    + ",\"nome\":" + texto(m.getNome())
                    + ",\"unidade\":" + texto(m.getUnidade())
                    + ",\"tipo\":" + texto(m.getTipo())
                    + ",\"quantidade\":" + m.getQuantidade()
                    + ",\"minimo\":" + m.getEstoqueMinimo()
                    + ",\"repor\":" + m.precisaReposicao() + "}");
        }
        return "[" + String.join(",", itens) + "]";
    }

    private static String historico(List<Movimentacao> lista) {
        List<String> itens = new ArrayList<>();
        for (Movimentacao m : lista) {
            itens.add("{\"dataHora\":" + texto(m.getDataHora())
                    + ",\"tipo\":" + texto(m.getTipo())
                    + ",\"material\":" + texto(m.getMaterial().getNome())
                    + ",\"quantidade\":" + m.getQuantidade()
                    + ",\"saldo\":" + m.getSaldo() + "}");
        }
        return "[" + String.join(",", itens) + "]";
    }

    /** Converte um texto Java em texto JSON, escapando caracteres especiais. */
    private static String texto(String valor) {
        StringBuilder s = new StringBuilder("\"");
        for (char c : valor.toCharArray()) {
            if (c == '"' || c == '\\') s.append('\\').append(c);
            else if (c < 32) s.append(String.format("\\u%04x", (int) c));
            else s.append(c);
        }
        return s.append('"').toString();
    }

    private static void json(HttpExchange troca, int status, String corpo) throws IOException {
        responder(troca, status, "application/json", corpo.getBytes(StandardCharsets.UTF_8));
    }

    private static void responder(HttpExchange troca, int status, String tipo, byte[] corpo) throws IOException {
        troca.getResponseHeaders().set("Content-Type", tipo + "; charset=utf-8");
        troca.sendResponseHeaders(status, corpo.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }
}
