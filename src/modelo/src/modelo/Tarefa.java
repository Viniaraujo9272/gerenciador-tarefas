package modelo;

/** Classe base: tarefa simples, sem prazo. */
public class Tarefa {
    private int id;
    private String titulo;
    private String descricao;
    private Prioridade prioridade;
    private boolean concluida;

    public Tarefa(int id, String titulo, String descricao, Prioridade prioridade, boolean concluida) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.concluida = concluida;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public Prioridade getPrioridade() { return prioridade; }
    public boolean isConcluida() { return concluida; }

    /** Texto do prazo (tarefa simples não tem prazo). */
    public String getPrazoTexto() {
        return "";
    }

    /** Tipo gravado no arquivo, para recriar o objeto certo ao carregar. */
    public String getTipo() {
        return "SIMPLES";
    }
}
