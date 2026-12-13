# Roteiro do vídeo (cerca de 8 minutos; máximo 10)

**0:00 – Apresentação (30 s)**
Seu nome, a disciplina e o problema: controlar materiais e avisar quando estão acabando.

**0:30 – POO (4 min), mostrando o código**
1. `Material.java`: classe, atributos `private` (encapsulamento), construtor e validações.
2. `MaterialComum` e `MaterialCritico`: herança (`extends`, `super`) e polimorfismo (`precisaReposicao`).
3. `Movimentacao`, `Entrada`, `Saida`: abstração e polimorfismo (`aplicar`).
4. `Almoxarifado.java`: listas de objetos; `Main.java`: criação do objeto.
5. `Servidor.java` e `app.js`: a tela envia o pedido, o Java valida e responde.

**4:30 – Demonstração (3 min 30 s)**
Reinicie o servidor antes de gravar.
1. Consultar materiais: a Caneta azul aparece como "Repor" (8, mínimo 20). A Luva aparece como "Repor" por ser crítica (14, mínimo 10, limite 15).
2. Cadastrar "Grampeador", unidade, quantidade 5, mínimo 2, comum.
3. Registrar entrada de 30 canetas.
4. Registrar saída de 100 resmas de Papel A4: mostrar o erro de estoque insuficiente.
5. Registrar saída de 35 resmas: o papel passa a precisar de reposição.
6. Consultar estoque baixo.
7. Histórico: a saída recusada não aparece.

**8:00 – Encerramento (30 s)**
