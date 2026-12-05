package view;

import dao.ClienteDAO;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Cliente;

public class PainelClientes extends JPanel {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private JTextField txtId;
    private JTextField txtNome;
    private JTextField txtWhatsapp;
    private JTextField txtEmail;
    private JTextField txtBusca;
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    public PainelClientes() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIStyle.COR_FUNDO);
        setBorder(new EmptyBorder(28, 32, 28, 32));

        inicializarComponentes();
        configurarAtalhoEsc();
        atualizarDados("");
    }

    private void inicializarComponentes() {
        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Gerenciar Clientes");
        titulo.setFont(UIStyle.FONTE_TITULO);
        titulo.setForeground(UIStyle.COR_TEXTO);

        JLabel sub = new JLabel("Cadastre novos clientes ou selecione um registro na tabela para editar.");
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

        txtId = UIStyle.criarCampoTexto(false);
        txtId.setText("Auto");
        txtNome = UIStyle.criarCampoTexto(true);
        txtWhatsapp = UIStyle.criarCampoTexto(true);
        txtEmail = UIStyle.criarCampoTexto(true);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.10; cardForm.add(UIStyle.criarLabelCampo("ID"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.55; cardForm.add(UIStyle.criarLabelCampo("Nome Completo *"), gbc);
        gbc.gridx = 2; gbc.weightx = 0.35; cardForm.add(UIStyle.criarLabelCampo("WhatsApp *"), gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0.10; cardForm.add(txtId, gbc);
        gbc.gridx = 1; gbc.weightx = 0.55; cardForm.add(txtNome, gbc);
        gbc.gridx = 2; gbc.weightx = 0.35; cardForm.add(txtWhatsapp, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.gridwidth = 2; gbc.insets = new Insets(12, 6, 4, 6);
        cardForm.add(UIStyle.criarLabelCampo("E-mail"), gbc);

        gbc.gridy = 3;
        gbc.gridx = 0; gbc.gridwidth = 2; gbc.insets = new Insets(4, 6, 12, 6);
        cardForm.add(txtEmail, gbc);

        JPanel barraBotoes = new JPanel(new BorderLayout());
        barraBotoes.setOpaque(false);

        JPanel botoesEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoesEsquerda.setOpaque(false);

        JButton btnSalvar = UIStyle.criarBotao("Salvar", UIStyle.COR_PRIMARIA, Color.WHITE);
        JButton btnAtualizar = UIStyle.criarBotao("Atualizar", UIStyle.COR_SECUNDARIA, Color.WHITE);
        JButton btnLimpar = UIStyle.criarBotao("Limpar", UIStyle.COR_DESABILITADO, UIStyle.COR_TEXTO);

        btnSalvar.addActionListener(e -> salvarCliente());
        btnAtualizar.addActionListener(e -> atualizarCliente());
        btnLimpar.addActionListener(e -> limparFormulario());

        botoesEsquerda.add(btnSalvar);
        botoesEsquerda.add(btnAtualizar);
        botoesEsquerda.add(btnLimpar);

        JButton btnExcluir = UIStyle.criarBotao("Excluir", UIStyle.COR_PERIGO, Color.WHITE);
        btnExcluir.addActionListener(e -> excluirCliente());

        barraBotoes.add(botoesEsquerda, BorderLayout.WEST);
        barraBotoes.add(btnExcluir, BorderLayout.EAST);

        gbc.gridy = 4;
        gbc.gridx = 0; gbc.gridwidth = 3; gbc.insets = new Insets(6, 6, 2, 6);
        cardForm.add(barraBotoes, gbc);

        JPanel blocoNorte = new JPanel(new BorderLayout(0, 16));
        blocoNorte.setOpaque(false);
        blocoNorte.add(topo, BorderLayout.NORTH);
        blocoNorte.add(cardForm, BorderLayout.CENTER);
        add(blocoNorte, BorderLayout.NORTH);

        JPanel cardTabela = UIStyle.criarCard();
        cardTabela.setLayout(new BorderLayout(0, 12));

        JPanel painelBusca = new JPanel(new BorderLayout(12, 0));
        painelBusca.setOpaque(false);
        txtBusca = UIStyle.criarCampoTexto(true);
        txtBusca.setToolTipText("Digite o nome ou telefone para filtrar");
        JButton btnBuscar = UIStyle.criarBotao("Buscar", UIStyle.COR_PRIMARIA, Color.WHITE);
        btnBuscar.addActionListener(e -> atualizarDados(txtBusca.getText().trim()));
        txtBusca.addActionListener(e -> atualizarDados(txtBusca.getText().trim()));

        painelBusca.add(txtBusca, BorderLayout.CENTER);
        painelBusca.add(btnBuscar, BorderLayout.EAST);
        cardTabela.add(painelBusca, BorderLayout.NORTH);

        String[] colunas = {"ID", "Nome Completo", "WhatsApp", "E-mail"};
        modeloTabela = UIStyle.criarModeloTabela(colunas);
        tabela = new JTable(modeloTabela);
        UIStyle.estilizarTabela(tabela);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1) {
                int row = tabela.getSelectedRow();
                txtId.setText(modeloTabela.getValueAt(row, 0).toString());
                txtNome.setText(modeloTabela.getValueAt(row, 1).toString());
                txtWhatsapp.setText(modeloTabela.getValueAt(row, 2).toString());
                Object em = modeloTabela.getValueAt(row, 3);
                txtEmail.setText(em != null ? em.toString() : "");
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        cardTabela.add(scroll, BorderLayout.CENTER);

        add(cardTabela, BorderLayout.CENTER);
    }

    private void salvarCliente() {
        if (!txtId.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Clique em 'Limpar' antes de cadastrar um novo cliente.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nome = txtNome.getText().trim();
        String whats = txtWhatsapp.getText().trim();
        String email = txtEmail.getText().trim();

        if (nome.isEmpty() || whats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha os campos obrigatórios: Nome Completo e WhatsApp.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            clienteDAO.inserir(new Cliente(0, nome, whats, email));
            limparFormulario();
            atualizarDados("");
            JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso!", "TechLaudo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar cliente:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarCliente() {
        if (txtId.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para atualizar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nome = txtNome.getText().trim();
        String whats = txtWhatsapp.getText().trim();
        if (nome.isEmpty() || whats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome Completo e WhatsApp são obrigatórios.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText());
            clienteDAO.atualizar(new Cliente(id, nome, whats, txtEmail.getText().trim()));
            limparFormulario();
            atualizarDados("");
            JOptionPane.showMessageDialog(this, "Dados do cliente atualizados!", "TechLaudo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar cliente:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirCliente() {
        if (txtId.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int id = Integer.parseInt(txtId.getText());
            if (clienteDAO.possuiEquipamentos(id)) {
                JOptionPane.showMessageDialog(this, "Não é possível excluir: este cliente possui equipamentos vinculados.", "Regra de Negócio", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int resp = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir este cliente?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (resp == JOptionPane.YES_OPTION) {
                clienteDAO.excluir(id);
                limparFormulario();
                atualizarDados("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir cliente:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void limparFormulario() {
        txtId.setText("Auto");
        txtNome.setText("");
        txtWhatsapp.setText("");
        txtEmail.setText("");
        tabela.clearSelection();
    }

    public final void atualizarDados(String filtro) {
        modeloTabela.setRowCount(0);
        try {
            for (Cliente c : clienteDAO.listar(filtro)) {
                modeloTabela.addRow(new Object[]{
                    String.format("%02d", c.getIdCliente()),
                    c.getNomeCompleto(),
                    c.getTelefoneWhatsapp(),
                    c.getEmail()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao consultar clientes:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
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