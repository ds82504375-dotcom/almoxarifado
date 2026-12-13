# Sistema de Almoxarifado

Projeto de Programação Orientada a Objetos para controlar os materiais de uma empresa: cadastro, entradas, saídas, quantidade disponível e aviso de estoque baixo.

## Funcionalidades
- Cadastrar material (comum ou crítico)
- Consultar materiais, com busca por nome
- Registrar entrada
- Registrar saída (impede retirar mais que o estoque)
- Consultar estoque baixo
- Histórico de movimentação

## Tecnologias
- Backend: Java (servidor HTTP do próprio JDK, sem bibliotecas externas)
- Frontend: HTML, CSS e JavaScript

## Como executar
1. Instale o JDK 11 ou superior.
2. Windows: dê dois cliques em `executar.bat`. Linux/macOS: `sh executar.sh`.
3. Abra http://localhost:8080 no navegador.
4. Para encerrar, pressione Ctrl+C no terminal.

Os dados ficam em memória: ao reiniciar o servidor, voltam os três materiais de exemplo.

## Estrutura
```
src/almoxarifado/
  Main.java              inicia o sistema
  modelo/                Material, MaterialComum, MaterialCritico,
                         Movimentacao, Entrada, Saida
  servico/Almoxarifado   regras do almoxarifado
  web/Servidor           API HTTP
frontend/                index.html, style.css, app.js
```

## Conceitos de POO aplicados
| Conceito | Onde está |
|---|---|
| Classes e objetos | `Material`, `Almoxarifado`; objeto criado em `Main` |
| Encapsulamento | atributos `private` em `Material` e `Movimentacao` |
| Construtor | `Material(...)` valida os dados iniciais |
| Abstração | classes abstratas `Material` e `Movimentacao` |
| Herança | `MaterialComum` e `MaterialCritico`; `Entrada` e `Saida` |
| Polimorfismo | `precisaReposicao()` e `aplicar()` |
| Validação | `adicionar()` e `retirar()` |

## Regra de reposição
- Comum: quantidade menor ou igual ao mínimo.
- Crítico: quantidade menor ou igual a 1,5 vez o mínimo.

## API
| Método | Rota | Ação |
|---|---|---|
| GET | /api/materiais?busca= | consultar |
| POST | /api/materiais | cadastrar |
| POST | /api/entradas | registrar entrada |
| POST | /api/saidas | registrar saída |
| GET | /api/estoque-baixo | estoque baixo |
| GET | /api/historico | histórico |
