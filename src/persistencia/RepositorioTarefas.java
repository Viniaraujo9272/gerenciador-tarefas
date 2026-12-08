package persistencia;

import modelo.Prioridade;
import modelo.Tarefa;
import modelo.TarefaComPrazo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda as tarefas em memória (CRUD) e as persiste em um arquivo CSV.
 * Formato de cada linha: tipo;id;titulo;descricao;prioridade;concluida;prazo
 */
public class RepositorioTarefas {
    private final Path arquivo;
    private final List<Tarefa> tarefas = new ArrayList<>();
    private int proximoId = 1;

    public RepositorioTarefas(String caminho) {
        this.arquivo = Paths.get(caminho);
        carregar();
    }

    // ---------- CRUD ----------

    public void adicionar(Tarefa t) {
        t.setId(proximoId++);
        tarefas.add(t);
        salvar();
    }

    public List<Tarefa> listar() {
        return new ArrayList<>(tarefas);
    }

    /** Substitui a tarefa que tem o mesmo id da recebida. */
    public boolean atualizar(Tarefa nova) {
        for (int i = 0; i < tarefas.size(); i++) {
            if (tarefas.get(i).getId() == nova.getId()) {
                tarefas.set(i, nova);
                salvar();
                return true;
            }
        }
        return false;
    }

    public boolean remover(int id) {
        boolean removeu = tarefas.removeIf(t -> t.getId() == id);
        if (removeu) salvar();
        return removeu;
    }

    // ---------- Persistência ----------

    private void salvar() {
        List<String> linhas = new ArrayList<>();
        for (Tarefa t : tarefas) {
            linhas.add(String.join(";",
                    t.getTipo(),
                    String.valueOf(t.getId()),
                    escapar(t.getTitulo()),
                    escapar(t.getDescricao()),
                    t.getPrioridade().name(),
                    String.valueOf(t.isConcluida()),
                    t.getPrazoTexto()));
        }
        try {
            if (arquivo.getParent() != null) Files.createDirectories(arquivo.getParent());
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar o arquivo: " + e.getMessage(), e);
        }
    }

    private void carregar() {
        if (!Files.exists(arquivo)) return;
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                if (linha.isBlank()) continue;
                String[] c = linha.split(";", -1);
                int id = Integer.parseInt(c[1]);
                String titulo = desescapar(c[2]);
                String descricao = desescapar(c[3]);
                Prioridade prioridade = Prioridade.valueOf(c[4]);
                boolean concluida = Boolean.parseBoolean(c[5]);

                Tarefa t;
                if (c[0].equals("COM_PRAZO")) {
                    LocalDate prazo = LocalDate.parse(c[6], TarefaComPrazo.FORMATO);
                    t = new TarefaComPrazo(id, titulo, descricao, prioridade, concluida, prazo);
                } else {
                    t = new Tarefa(id, titulo, descricao, prioridade, concluida);
                }
                tarefas.add(t);
                if (id >= proximoId) proximoId = id + 1;
            }
        } catch (IOException | RuntimeException e) {
            throw new RuntimeException("Erro ao ler o arquivo de dados: " + e.getMessage(), e);
        }
    }

    // Evita que ';' e quebras de linha digitados pelo usuário quebrem o CSV.
    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace(";", "\\p").replace("\n", "\\n").replace("\r", "");
    }

    private static String desescapar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' && i + 1 < s.length()) {
                char prox = s.charAt(++i);
                sb.append(prox == 'p' ? ';' : prox == 'n' ? '\n' : prox);
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}
