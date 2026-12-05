package view;

import dao.ClienteDAO;
import dao.EquipamentoDAO;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Cliente;
import model.Equipamento;

public class PainelEquipamentos extends JPanel {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final EquipamentoDAO equipamentoDAO = new EquipamentoDAO();
    private List<Equipamento> listaAtual;

    private JTextField txtId;
    private JComboBox<Cliente> cbCliente;
    private JComboBox<String> cbTipo;
    private JTextField txtProcessador;
    private JTextField txtPlacaMae;
    private JTextField txtMemoriaRam;
    private JTextField txtBusca;
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    public PainelEquipamentos() {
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

        JLabel titulo = new JLabel("Gerenciar Equipamentos");
        titulo.setFont(UIStyle.FONTE_TITULO);
        titulo.setForeground(UIStyle.COR_TEXTO);

        JLabel sub = new JLabel("Vincule o equipamento de hardware a um cliente cadastrado.");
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

        cbCliente = new JComboBox<>();
        cbCliente.setFont(UIStyle.FONTE_INPUT);
        cbCliente.setPreferredSize(new Dimension(250, 36));
        cbCliente.setBackground(Color.WHITE);

        cbTipo = new JComboBox<>(new String[]{"Notebook", "Desktop", "All-in-One", "Servidor"});
        cbTipo.setFont(UIStyle.FONTE_INPUT);
        cbTipo.setPreferredSize(new Dimension(160, 36));
        cbTipo.setBackground(Color.WHITE);

        txtProcessador = UIStyle.criarCampoTexto(true);
        txtPlacaMae = UIStyle.criarCampoTexto(true);
        txtMemoriaRam = UIStyle.criarCampoTexto(true);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.10; cardForm.add(UIStyle.criarLabelCampo("ID"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.55; cardForm.add(UIStyle.criarLabelCampo("Cliente Proprietário *"), gbc);
        gbc.gridx = 2; gbc.weightx = 0.35; cardForm.add(UIStyle.criarLabelCampo("Tipo *"), gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0.10; cardForm.add(txtId, gbc);
        gbc.gridx = 1; gbc.weightx = 0.55; cardForm.add(cbCliente, gbc);
        gbc.gridx = 2; gbc.weightx = 0.35; cardForm.add(cbTipo, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(12, 6, 4, 6);
        gbc.gridx = 0; gbc.weightx = 0.34; cardForm.add(UIStyle.criarLabelCampo("Processador"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.33; cardForm.add(UIStyle.criarLabelCampo("Placa-mãe"), gbc);
        gbc.gridx = 2; gbc.weightx = 0.33; cardForm.add(UIStyle.criarLabelCampo("Memória RAM"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(4, 6, 12, 6);
        gbc.gridx = 0; cardForm.add(txtProcessador, gbc);
        gbc.gridx = 1; cardForm.add(txtPlacaMae, gbc);
        gbc.gridx = 2; cardForm.add(txtMemoriaRam, gbc);

        JPanel barraBotoes = new JPanel(new BorderLayout());
        barraBotoes.setOpaque(false);

        JPanel botoesEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoesEsquerda.setOpaque(false);

        JButton btnSalvar = UIStyle.criarBotao("Salvar", UIStyle.COR_PRIMARIA, Color.WHITE);
        JButton btnAtualizar = UIStyle.criarBotao("Atualizar", UIStyle.COR_SECUNDARIA, Color.WHITE);
        JButton btnLimpar = UIStyle.criarBotao("Limpar", UIStyle.COR_DESABILITADO, UIStyle.COR_TEXTO);

        btnSalvar.addActionListener(e -> salvarEquipamento());
        btnAtualizar.addActionListener(e -> atualizarEquipamento());
        btnLimpar.addActionListener(e -> limparFormulario());

        botoesEsquerda.add(btnSalvar);
        botoesEsquerda.add(btnAtualizar);
        botoesEsquerda.add(btnLimpar);

        JButton btnExcluir = UIStyle.criarBotao("Excluir", UIStyle.COR_PERIGO, Color.WHITE);
        btnExcluir.addActionListener(e -> excluirEquipamento());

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
        JButton btnBuscar = UIStyle.criarBotao("Buscar", UIStyle.COR_PRIMARIA, Color.WHITE);
        btnBuscar.addActionListener(e -> filtrarTabela(txtBusca.getText().trim()));
        txtBusca.addActionListener(e -> filtrarTabela(txtBusca.getText().trim()));

        painelBusca.add(txtBusca, BorderLayout.CENTER);
        painelBusca.add(btnBuscar, BorderLayout.EAST);
        cardTabela.add(painelBusca, BorderLayout.NORTH);

        String[] colunas = {"ID", "Cliente", "Tipo", "Processador", "Placa-mãe", "Memória RAM"};
        modeloTabela = UIStyle.criarModeloTabela(colunas);
        tabela = new JTable(modeloTabela);
        UIStyle.estilizarTabela(tabela);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1 && listaAtual != null) {
                int row = tabela.getSelectedRow();
                Equipamento eq = listaAtual.get(row);
                txtId.setText(String.format("%02d", eq.getIdEquipamento()));
                selecionarClienteNoCombo(eq.getCliente());
                cbTipo.setSelectedItem(eq.getTipo());
                txtProcessador.setText(eq.getProcessador());
                txtPlacaMae.setText(eq.getPlacaMae());
                txtMemoriaRam.setText(eq.getMemoriaRam());
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        cardTabela.add(scroll, BorderLayout.CENTER);

        add(cardTabela, BorderLayout.CENTER);
    }

    private void selecionarClienteNoCombo(Cliente alvo) {
        if (alvo == null) return;
        for (int i = 0; i < cbCliente.getItemCount(); i++) {
            if (cbCliente.getItemAt(i).getIdCliente() == alvo.getIdCliente()) {
                cbCliente.setSelectedIndex(i);
                break;
            }
        }
    }

    private void salvarEquipamento() {
        if (!txtId.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Clique em 'Limpar' antes de cadastrar um novo equipamento.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Cliente dono = (Cliente) cbCliente.getSelectedItem();
        if (dono == null) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente proprietário.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Equipamento eq = new Equipamento(
                    0,
                    cbTipo.getSelectedItem().toString(),
                    txtProcessador.getText().trim(),
                    txtPlacaMae.getText().trim(),
                    txtMemoriaRam.getText().trim(),
                    dono
            );
            equipamentoDAO.inserir(eq);
            limparFormulario();
            filtrarTabela("");
            JOptionPane.showMessageDialog(this, "Equipamento cadastrado com sucesso!", "TechLaudo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar equipamento:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarEquipamento() {
        if (txtId.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Selecione um equipamento na tabela para atualizar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int id = Integer.parseInt(txtId.getText());
            Equipamento eq = new Equipamento(
                    id,
                    cbTipo.getSelectedItem().toString(),
                    txtProcessador.getText().trim(),
                    txtPlacaMae.getText().trim(),
                    txtMemoriaRam.getText().trim(),
                    (Cliente) cbCliente.getSelectedItem()
            );
            equipamentoDAO.atualizar(eq);
            limparFormulario();
            filtrarTabela("");
            JOptionPane.showMessageDialog(this, "Equipamento atualizado com sucesso!", "TechLaudo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar equipamento:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirEquipamento() {
        if (txtId.getText().equals("Auto")) {
            JOptionPane.showMessageDialog(this, "Selecione um equipamento na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int id = Integer.parseInt(txtId.getText());
            if (equipamentoDAO.possuiOrdensServico(id)) {
                JOptionPane.showMessageDialog(this, "Não é possível excluir: este equipamento possui Ordens de Serviço vinculadas.", "Regra de Negócio", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int resp = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir este equipamento?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (resp == JOptionPane.YES_OPTION) {
                equipamentoDAO.excluir(id);
                limparFormulario();
                filtrarTabela("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir equipamento:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void limparFormulario() {
        txtId.setText("Auto");
        if (cbCliente.getItemCount() > 0) cbCliente.setSelectedIndex(0);
        cbTipo.setSelectedIndex(0);
        txtProcessador.setText("");
        txtPlacaMae.setText("");
        txtMemoriaRam.setText("");
        tabela.clearSelection();
    }

    public final void atualizarDados() {
        try {
            cbCliente.removeAllItems();
            for (Cliente c : clienteDAO.listar("")) {
                cbCliente.addItem(c);
            }
            filtrarTabela("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarTabela(String filtro) {
        modeloTabela.setRowCount(0);
        try {
            listaAtual = equipamentoDAO.listar(filtro);
            for (Equipamento eq : listaAtual) {
                modeloTabela.addRow(new Object[]{
                    String.format("%02d", eq.getIdEquipamento()),
                    eq.getCliente().getNomeCompleto(),
                    eq.getTipo(),
                    eq.getProcessador(),
                    eq.getPlacaMae(),
                    eq.getMemoriaRam()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao consultar equipamentos:\n" + ex.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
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