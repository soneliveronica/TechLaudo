package view;

import dao.EquipamentoDAO;
import dao.OrdemServicoDAO;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Equipamento;
import model.OrdemServico;

public class PainelOrdensServico extends JPanel {

    private final EquipamentoDAO equipamentoDAO = new EquipamentoDAO();
    private final OrdemServicoDAO osDAO = new OrdemServicoDAO();
    private List<OrdemServico> listaAtual;

    private JTextField txtIdOs;
    private JComboBox<Equipamento> cbEquipamento;
    private JTextField txtDataEntrada;
    private JComboBox<String> cbStatus;
    private JTextField txtServico;
    private JTextField txtProblema;
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private String filtroStatusAtual = "Todas";
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PainelOrdensServico() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIStyle.COR_FUNDO);
        setBorder(new EmptyBorder(28, 32, 28, 32));

        inicializarComponentes();
        configurarAtalhoEsc();
        atualizarDados();
    }

    private void inicializarComponentes() {
        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Ordens de Serviço (OS)");
        titulo.setFont(UIStyle.FONTE_TITULO);
        titulo.setForeground(UIStyle.COR_TEXTO);

        JLabel sub = new JLabel("Abra novos atendimentos, atualize o status da bancada ou emita o resumo técnico.");
        sub.setFont(UIStyle.FONTE_SUBTITULO);
        sub.setForeground(UIStyle.COR_TEXTO_SEC);

        topo.add(titulo);
        topo.add(Box.createVerticalStrut(4));
        topo.add(sub);

        JPanel cardForm = UIStyle.criarCard();
        cardForm.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 4, 6);

        txtIdOs = UIStyle.criarCampoTexto(false);
        txtIdOs.setText("Auto");

        cbEquipamento = new JComboBox<>();
        cbEquipamento.setFont(UIStyle.FONTE_INPUT);
        cbEquipamento.setPreferredSize(new Dimension(280, 36));
        cbEquipamento.setBackground(Color.WHITE);

        txtDataEntrada = UIStyle.criarCampoTexto(true);
        txtDataEntrada.setText(LocalDate.now().format(fmt));

        cbStatus = new JComboBox<>(new String[]{"Em Análise", "Em Andamento", "Concluído"});
        cbStatus.setFont(UIStyle.FONTE_INPUT);
        cbStatus.setPreferredSize(new Dimension(160, 36));
        cbStatus.setBackground(Color.WHITE);

        txtServico = UIStyle.criarCampoTexto(true);
        txtProblema = UIStyle.criarCampoTexto(true);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.08; cardForm.add(UIStyle.criarLabelCampo("Nº OS"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.48; cardForm.add(UIStyle.criarLabelCampo("Equipamento / Cliente *"), gbc);
        gbc.gridx = 2; gbc.weightx = 0.18; cardForm.add(UIStyle.criarLabelCampo("Data Entrada"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.26; cardForm.add(UIStyle.criarLabelCampo("Status *"), gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; cardForm.add(txtIdOs, gbc);
        gbc.gridx = 1; cardForm.add(cbEquipamento, gbc);
        gbc.gridx = 2; cardForm.add(txtDataEntrada, gbc);
        gbc.gridx = 3; cardForm.add(cbStatus, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(12, 6, 4, 6);
        gbc.gridx = 0; gbc.gridwidth = 2; cardForm.add(UIStyle.criarLabelCampo("Serviço Contratado *"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 2; cardForm.add(UIStyle.criarLabelCampo("Problema Relatado *"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(4, 6, 12, 6);
        gbc.gridx = 0; gbc.gridwidth = 2; cardForm.add(txtServico, gbc);
        gbc.gridx = 2; gbc.gridwidth = 2; cardForm.add(txtProblema, gbc);

        JPanel barraBotoes = new JPanel(new BorderLayout());
        barraBotoes.setOpaque(false);

        JPanel botoesEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoesEsquerda.setOpaque(false);

        JButton btnAbrir = UIStyle.criarBotao("Abrir OS", UIStyle.COR_PRIMARIA, Color.WHITE);
        JButton btnAtualizar = UIStyle.criarBotao("Atualizar Status", UIStyle.COR_SECUNDARIA, Color.WHITE);
        btnAtualizar.setPreferredSize(new Dimension(150, 36));
        JButton btnResumo = UIStyle.criarBotao("Resumo", UIStyle.COR_DESABILITADO, UIStyle.COR_TEXTO);
        JButton btnLimpar = UIStyle.criarBotao("Limpar", UIStyle.COR_DESABILITADO, UIStyle.COR_TEXTO);

        btnAbrir.addActionListener(e -> abrirOs());
        btnAtualizar.addActionListener(e -> atualizarOs());
        btnResumo.addActionListener(e -> exibirResumoOs());
        btnLimpar.addActionListener(e -> limparFormulario());

        botoesEsquerda.add(btnAbrir);
        botoesEsquerda.add(btnAtualizar);
        botoesEsquerda.add(btnResumo);
        botoesEsquerda.add(btnLimpar);

        JButton btnExcluir = UIStyle.criarBotao("Excluir", UIStyle.COR_PERIGO, Color.WHITE);
        btnExcluir.addActionListener(e -> excluirOs());

        barraBotoes.add(botoesEsquerda, BorderLayout.WEST);
        barraBotoes.add(btnExcluir, BorderLayout.EAST);

        gbc.gridy = 4;
        gbc.gridx = 0; gbc.gridwidth = 4; gbc.insets = new Insets(6, 6, 2, 6);
        cardForm.add(barraBotoes, gbc);

        JPanel blocoNorte = new JPanel(new BorderLayout(0, 16));
        blocoNorte.setOpaque(false);
        blocoNorte.add(topo, BorderLayout.NORTH);
        blocoNorte.add(cardForm, BorderLayout.CENTER);
        add(blocoNorte, BorderLayout.NORTH);

        JPanel cardTabela = UIStyle.criarCard();
        cardTabela.setLayout(new BorderLayout(0, 12));

        JPanel painelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        painelFiltros.setOpaque(false);
        painelFiltros.add(UIStyle.criarLabelCampo("Filtrar por status:"));

        ButtonGroup grupoFiltros = new ButtonGroup();
        String[] opcoes = {"Todas", "Em Análise", "Em Andamento", "Concluído"};
        for (String op : opcoes) {
            JRadioButton rb = new JRadioButton(op, op.equals("Todas"));
            rb.setFont(UIStyle.FONTE_INPUT);
            rb.setForeground(UIStyle.COR_TEXTO);
            rb.setBackground(Color.WHITE);
            rb.setFocusPainted(false);
            rb.addActionListener(e -> {
                filtroStatusAtual = op;
                filtrarTabela();
            });
            grupoFiltros.add(rb);
            painelFiltros.add(rb);
        }
        cardTabela.add(painelFiltros, BorderLayout.NORTH);

        String[] colunas = {"Nº OS", "Data", "Cliente", "Equipamento", "Serviço", "Status"};
        modeloTabela = UIStyle.criarModeloTabela(colunas);
        tabela = new JTable(modeloTabela);
        UIStyle.estilizarTabela(tabela);
        UIStyle.aplicarRendererStatus(tabela.getColumnModel().getColumn(5));

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1 && listaAtual != null) {
                int row = tabela.getSelectedRow();
                OrdemServico os = listaAtual.get(row);
                txtIdOs.setText("#" + os.getIdOs());
                selecionarEquipamentoNoCombo(os.getEquipamento());
                txtDataEntrada.setText(os.getDataEntrada().format(fmt));
                cbStatus.setSelectedItem(os.getStatusOs());
                txtServico.setText(os.getServicoContratado());
                txtProblema.setText(os.getProblemaRelatado());
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        cardTabela.add(scroll, BorderLayout.CENTER);

        add(cardTabela, BorderLayout.CENTER);
    }

    private void selecionarEquipamentoNoCombo(Equipamento alvo) {
        if (alvo == null) return;
        for (int i = 0; i < cbEquipamento.getItemCount(); i++) {
            if (cbEquipamento.getItemAt(i).getIdEquipamento() == alvo.getIdEquipamento()) {
                cbEquipamento.setSelectedIndex(i);
                break;
            }
        }
    }

    private void abrirOs() {
        if (!txtIdOs.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Clique em 'Limpar' antes de abrir uma nova OS.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Equipamento eq = (Equipamento) cbEquipamento.getSelectedItem();
        String servico = txtServico.getText().trim();
        String problema = txtProblema.getText().trim();

        if (eq == null || servico.isEmpty() || problema.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione o equipamento e preencha Serviço Contratado e Problema Relatado.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate data;
        try {
            data = LocalDate.parse(txtDataEntrada.getText().trim(), fmt);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Utilize o formato dd/MM/aaaa.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            OrdemServico nova = new OrdemServico(0, data, servico, problema, cbStatus.getSelectedItem().toString(), eq);
            osDAO.inserir(nova);
            limparFormulario();
            filtrarTabela();
            JOptionPane.showMessageDialog(this, "Ordem de Serviço #" + nova.getIdOs() + " aberta com sucesso!", "TechLaudo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir OS:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarOs() {
        if (txtIdOs.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Selecione uma Ordem de Serviço na tabela para atualizar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDate data;
        try {
            data = LocalDate.parse(txtDataEntrada.getText().trim(), fmt);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Utilize o formato dd/MM/aaaa.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idOs = Integer.parseInt(txtIdOs.getText().replace("#", ""));
            OrdemServico os = new OrdemServico(
                    idOs,
                    data,
                    txtServico.getText().trim(),
                    txtProblema.getText().trim(),
                    cbStatus.getSelectedItem().toString(),
                    (Equipamento) cbEquipamento.getSelectedItem()
            );
            osDAO.atualizar(os);
            limparFormulario();
            filtrarTabela();
            JOptionPane.showMessageDialog(this, "Ordem de Serviço #" + idOs + " atualizada!", "TechLaudo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar OS:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exibirResumoOs() {
        if (txtIdOs.getText().equals("Auto") || tabela.getSelectedRow() == -1 || listaAtual == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma Ordem de Serviço na tabela para emitir o resumo.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        OrdemServico os = listaAtual.get(tabela.getSelectedRow());
        JTextArea area = new JTextArea(os.emitirResumoOs());
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBackground(UIStyle.COR_FUNDO);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        JOptionPane.showMessageDialog(this, area, "Comprovante — Ordem de Serviço #" + os.getIdOs(), JOptionPane.PLAIN_MESSAGE);
    }

    private void excluirOs() {
        if (txtIdOs.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Selecione uma Ordem de Serviço na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idOs = Integer.parseInt(txtIdOs.getText().replace("#", ""));
        int resp = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir a OS #" + idOs + "?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            try {
                osDAO.excluir(idOs);
                limparFormulario();
                filtrarTabela();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir OS:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void limparFormulario() {
        txtIdOs.setText("Auto");
        if (cbEquipamento.getItemCount() > 0) cbEquipamento.setSelectedIndex(0);
        txtDataEntrada.setText(LocalDate.now().format(fmt));
        cbStatus.setSelectedIndex(0);
        txtServico.setText("");
        txtProblema.setText("");
        tabela.clearSelection();
    }

    public final void atualizarDados() {
        try {
            cbEquipamento.removeAllItems();
            for (Equipamento eq : equipamentoDAO.listar("")) {
                cbEquipamento.addItem(eq);
            }
            filtrarTabela();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar equipamentos:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarTabela() {
        modeloTabela.setRowCount(0);
        try {
            listaAtual = osDAO.listar(filtroStatusAtual);
            for (OrdemServico os : listaAtual) {
                modeloTabela.addRow(new Object[]{
                    "#" + os.getIdOs(),
                    os.getDataEntrada().format(fmt),
                    os.getEquipamento().getCliente().getNomeCompleto(),
                    os.getEquipamento().getTipo() + " (" + os.getEquipamento().getProcessador() + ")",
                    os.getServicoContratado(),
                    os.getStatusOs()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao consultar Ordens de Serviço:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configurarAtalhoEsc() {
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "limpar");
        getActionMap().put("limpar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                limparFormulario();
            }
        });
    }
}