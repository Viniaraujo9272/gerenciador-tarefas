package app;

import gui.JanelaPrincipal;
import persistencia.RepositorioTarefas;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        RepositorioTarefas repositorio = new RepositorioTarefas("dados/tarefas.csv");
        SwingUtilities.invokeLater(() -> new JanelaPrincipal(repositorio).setVisible(true));
    }
}
