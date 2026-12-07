package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Herança: tarefa que também possui uma data de prazo. */
public class TarefaComPrazo extends Tarefa {
    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private LocalDate prazo;

    public TarefaComPrazo(int id, String titulo, String descricao, Prioridade prioridade,
                          boolean concluida, LocalDate prazo) {
        super(id, titulo, descricao, prioridade, concluida);
        this.prazo = prazo;
    }

    public LocalDate getPrazo() { return prazo; }

    @Override
    public String getPrazoTexto() {
        return prazo.format(FORMATO);
    }

    @Override
    public String getTipo() {
        return "COM_PRAZO";
    }
}
