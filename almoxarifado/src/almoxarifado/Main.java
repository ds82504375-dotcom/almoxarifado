package almoxarifado;

import almoxarifado.servico.Almoxarifado;
import almoxarifado.web.Servidor;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Almoxarifado almoxarifado = new Almoxarifado(); // OBJETO

        // Dados de exemplo para a demonstração
        almoxarifado.cadastrar("Papel A4", "resma", 40, 10, false);
        almoxarifado.cadastrar("Caneta azul", "unidade", 8, 20, false);
        almoxarifado.cadastrar("Luva de proteção", "par", 14, 10, true);

        new Servidor(almoxarifado).iniciar(8080);
    }
}
