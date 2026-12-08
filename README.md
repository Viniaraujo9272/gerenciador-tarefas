# Gerenciador de Tarefas

Sistema CRUD em Java com interface gráfica (Swing) e persistência de dados em arquivo CSV.

## Funcionalidades

- **Adicionar** tarefas com título, descrição, prioridade (Baixa, Média, Alta), prazo opcional e marcação de concluída.
- **Listar** todas as tarefas em uma tabela.
- **Atualizar** uma tarefa: clique na linha da tabela, edite os campos e clique em "Atualizar".
- **Remover** a tarefa selecionada (com confirmação).
- **Validação básica:** o título é obrigatório e o prazo, quando preenchido, deve estar no formato `dd/mm/aaaa`.
- **Persistência:** os dados são salvos automaticamente em `dados/tarefas.csv` a cada alteração e carregados ao abrir o programa.

## Estrutura do projeto

```
src/
├── app/            Main.java (ponto de entrada)
├── modelo/         Tarefa, TarefaComPrazo (herança), Prioridade (enum)
├── persistencia/   RepositorioTarefas (CRUD + leitura/gravação do CSV)
└── gui/            JanelaPrincipal (janela Swing)
dados/              tarefas.csv (criado automaticamente na primeira execução)
```

## Como executar

Requisito: **JDK 11 ou superior** instalado (verifique com `javac -version`).

1. Abra um terminal na pasta raiz do projeto (a que contém `src`).
2. Compile:
   - Linux/macOS: `javac -d out $(find src -name "*.java")`
   - Windows (PowerShell): `javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName`
3. Execute: `java -cp out app.Main`

Também funciona em IDEs (IntelliJ, Eclipse, VS Code): abra a pasta, marque `src` como pasta de código-fonte e execute `app.Main`.

> Execute sempre a partir da pasta raiz, para que o arquivo `dados/tarefas.csv` seja criado no lugar certo.
