package gui;

import modelo.Prioridade;
import modelo.Tarefa;
import modelo.TarefaComPrazo;
import persistencia.RepositorioTarefas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class JanelaPrincipal extends JFrame {
    private final RepositorioTarefas repositorio;

    private final JTextField campoTitulo = new JTextField(25);
    private final JTextArea campoDescricao = new JTextArea(3, 25);
    private final JComboBox<Prioridade> comboPrioridade = new JComboBox<>(Prioridade.values());
    private final JTextField campoPrazo = new JTextField(10);
    private final JCheckBox checkConcluida = new JCheckBox("Concluída");

    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new String[]{"ID", "Título", "Descrição", "Prioridade", "Prazo", "Concluída"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public JanelaPrincipal(RepositorioTarefas repositorio) {
        super("Gerenciador de Tarefas");
        this.repositorio = repositorio;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(criarFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) preencherFormularioComSelecao();
        });

        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);

        atualizarTabela();
        setSize(780, 520);
        setLocationRelativeTo(null);
    }

    // ---------- Montagem da tela ----------

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Dados da tarefa"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; p.add(new JLabel("Título:"), g);
        g.gridx = 1; g.gridwidth = 3; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        p.add(campoTitulo, g);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 1; g.fill = GridBagConstraints.NONE; g.weightx = 0;
        p.add(new JLabel("Descrição:"), g);
        g.gridx = 1; g.gridwidth = 3; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        p.add(new JScrollPane(campoDescricao), g);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 1; g.fill = GridBagConstraints.NONE; g.weightx = 0;
        p.add(new JLabel("Prioridade:"), g);
        g.gridx = 1; p.add(comboPrioridade, g);
        g.gridx = 2; p.add(new JLabel("Prazo (dd/mm/aaaa):"), g);
        g.gridx = 3; p.add(campoPrazo, g);

        g.gridx = 1; g.gridy = 3; p.add(checkConcluida, g);
        return p;
    }

    private JPanel criarBotoes() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton adicionar = new JButton("Adicionar");
        JButton atualizar = new JButton("Atualizar");
        JButton remover = new JButton("Remover");
        JButton limpar = new JButton("Limpar");

        adicionar.addActionListener(e -> adicionar());
        atualizar.addActionListener(e -> atualizar());
        remover.addActionListener(e -> remover());
        limpar.addActionListener(e -> limparFormulario());

        p.add(adicionar);
        p.add(atualizar);
        p.add(remover);
        p.add(limpar);
        return p;
    }

    // ---------- Ações do CRUD ----------

    private void adicionar() {
        Tarefa t = lerFormulario(0);
        if (t == null) return;
        repositorio.adicionar(t);
        atualizarTabela();
        limparFormulario();
    }

    private void atualizar() {
        int id = idSelecionado();
        if (id < 0) {
            mostrarAviso("Selecione uma tarefa na tabela para atualizar.");
            return;
        }
        Tarefa t = lerFormulario(id);
        if (t == null) return;
        repositorio.atualizar(t);
        atualizarTabela();
        limparFormulario();
    }

    private void remover() {
        int id = idSelecionado();
        if (id < 0) {
            mostrarAviso("Selecione uma tarefa na tabela para remover.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this, "Remover a tarefa selecionada?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            repositorio.remover(id);
            atualizarTabela();
            limparFormulario();
        }
    }

    // ---------- Auxiliares ----------

    /** Lê e valida o formulário. Retorna null (e mostra aviso) se algo estiver inválido. */
    private Tarefa lerFormulario(int id) {
        String titulo = campoTitulo.getText().trim();
        String descricao = campoDescricao.getText().trim();
        String prazoTexto = campoPrazo.getText().trim();
        Prioridade prioridade = (Prioridade) comboPrioridade.getSelectedItem();
        boolean concluida = checkConcluida.isSelected();

        if (titulo.isEmpty()) {
            mostrarAviso("O título é obrigatório.");
            return null;
        }
        if (prazoTexto.isEmpty()) {
            return new Tarefa(id, titulo, descricao, prioridade, concluida);
        }
        try {
            LocalDate prazo = LocalDate.parse(prazoTexto, TarefaComPrazo.FORMATO);
            return new TarefaComPrazo(id, titulo, descricao, prioridade, concluida, prazo);
        } catch (DateTimeParseException e) {
            mostrarAviso("Prazo inválido. Use o formato dd/mm/aaaa (ex.: 25/12/2026).");
            return null;
        }
    }

    private int idSelecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? -1 : (int) modeloTabela.getValueAt(linha, 0);
    }

    private void preencherFormularioComSelecao() {
        int id = idSelecionado();
        if (id < 0) return;
        for (Tarefa t : repositorio.listar()) {
            if (t.getId() == id) {
                campoTitulo.setText(t.getTitulo());
                campoDescricao.setText(t.getDescricao());
                comboPrioridade.setSelectedItem(t.getPrioridade());
                campoPrazo.setText(t.getPrazoTexto());
                checkConcluida.setSelected(t.isConcluida());
                return;
            }
        }
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        List<Tarefa> lista = repositorio.listar();
        for (Tarefa t : lista) {
            modeloTabela.addRow(new Object[]{
                    t.getId(), t.getTitulo(), t.getDescricao(), t.getPrioridade(),
                    t.getPrazoTexto(), t.isConcluida() ? "Sim" : "Não"});
        }
    }

    private void limparFormulario() {
        campoTitulo.setText("");
        campoDescricao.setText("");
        campoPrazo.setText("");
        comboPrioridade.setSelectedIndex(0);
        checkConcluida.setSelected(false);
        tabela.clearSelection();
    }

    private void mostrarAviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}
