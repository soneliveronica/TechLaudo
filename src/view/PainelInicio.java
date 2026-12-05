package view;

import dao.ClienteDAO;
import dao.OrdemServicoDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.OrdemServico;

public class PainelInicio extends JPanel {

    private final TelaPrincipal telaPrincipal;
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final OrdemServicoDAO osDAO = new OrdemServicoDAO();
    private JLabel lblTotalClientes;
    private JLabel lblOsAnalise;
    private JLabel lblOsConcluidas;
    private DefaultTableModel modeloTabela;

    public PainelInicio(TelaPrincipal telaPrincipal) {
        this.telaPrincipal = telaPrincipal;
        setLayout(new BorderLayout(0, 20));
        setBackground(UIStyle.COR_FUNDO);
        setBorder(new EmptyBorder(28, 32, 28, 32));

        inicializarComponentes();
        atualizarDados();
    }

    private void inicializarComponentes() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Painel de Controle");
        titulo.setFont(UIStyle.FONTE_TITULO);
        titulo.setForeground(UIStyle.COR_TEXTO);

        String dataHoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        JLabel lblData = new JLabel(dataHoje);
        lblData.setFont(UIStyle.FONTE_SUBTITULO);
        lblData.setForeground(UIStyle.COR_TEXTO_SEC);

        topo.add(titulo, BorderLayout.WEST);
        topo.add(lblData, BorderLayout.EAST);

        JPanel painelKpis = new JPanel(new GridLayout(1, 3, 20, 0));
        painelKpis.setOpaque(false);

        lblTotalClientes = new JLabel("00");
        lblOsAnalise = new JLabel("00");
        lblOsConcluidas = new JLabel("00");

        painelKpis.add(criarCardKpi("Clientes Cadastrados", lblTotalClientes));
        painelKpis.add(criarCardKpi("OS em Análise", lblOsAnalise));
        painelKpis.add(criarCardKpi("OS Concluídas", lblOsConcluidas));

        JPanel painelAtalhos = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        painelAtalhos.setOpaque(false);

        JButton btnNovoCliente = UIStyle.criarBotao("+ Novo Cliente", UIStyle.COR_PRIMARIA, Color.WHITE);
        btnNovoCliente.setPreferredSize(new Dimension(180, 40));
        btnNovoCliente.addActionListener(e -> telaPrincipal.navegarPara("CLIENTES"));

        JButton btnNovoEquip = UIStyle.criarBotao("+ Novo Equipamento", UIStyle.COR_SECUNDARIA, Color.WHITE);
        btnNovoEquip.setPreferredSize(new Dimension(195, 40));
        btnNovoEquip.addActionListener(e -> telaPrincipal.navegarPara("EQUIPAMENTOS"));

        JButton btnAbrirOs = UIStyle.criarBotao("+ Abrir OS", UIStyle.COR_SIDEBAR, Color.WHITE);
        btnAbrirOs.setPreferredSize(new Dimension(170, 40));
        btnAbrirOs.addActionListener(e -> telaPrincipal.navegarPara("OS"));

        painelAtalhos.add(btnNovoCliente);
        painelAtalhos.add(btnNovoEquip);
        painelAtalhos.add(btnAbrirOs);

        JPanel blocoSuperior = new JPanel();
        blocoSuperior.setLayout(new BoxLayout(blocoSuperior, BoxLayout.Y_AXIS));
        blocoSuperior.setOpaque(false);
        blocoSuperior.add(topo);
        blocoSuperior.add(Box.createVerticalStrut(20));
        blocoSuperior.add(painelKpis);
        blocoSuperior.add(Box.createVerticalStrut(20));
        blocoSuperior.add(painelAtalhos);

        add(blocoSuperior, BorderLayout.NORTH);

        JPanel cardTabela = UIStyle.criarCard();
        cardTabela.setLayout(new BorderLayout(0, 12));

        JLabel lblSecao = new JLabel("Últimas Ordens de Serviço");
        lblSecao.setFont(UIStyle.FONTE_SECAO);
        lblSecao.setForeground(UIStyle.COR_TEXTO);
        cardTabela.add(lblSecao, BorderLayout.NORTH);

        String[] colunas = {"Nº OS", "Data", "Cliente", "Equipamento", "Status"};
        modeloTabela = UIStyle.criarModeloTabela(colunas);
        JTable tabela = new JTable(modeloTabela);
        UIStyle.estilizarTabela(tabela);
        UIStyle.aplicarRendererStatus(tabela.getColumnModel().getColumn(4));

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        cardTabela.add(scroll, BorderLayout.CENTER);

        add(cardTabela, BorderLayout.CENTER);
    }

    private JPanel criarCardKpi(String titulo, JLabel valorLabel) {
        JPanel card = UIStyle.criarCard();
        card.setLayout(new BorderLayout(0, 8));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(UIStyle.FONTE_SUBTITULO);
        lblTitulo.setForeground(UIStyle.COR_TEXTO_SEC);

        valorLabel.setFont(UIStyle.FONTE_KPI);
        valorLabel.setForeground(UIStyle.COR_TEXTO);

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(valorLabel, BorderLayout.CENTER);
        return card;
    }

    public final void atualizarDados() {
        try {
            int totalClientes = clienteDAO.listar("").size();
            int emAnalise = osDAO.contarPorStatus("Em Análise");
            int concluidas = osDAO.contarPorStatus("Concluído");

            lblTotalClientes.setText(String.format("%02d", totalClientes));
            lblOsAnalise.setText(String.format("%02d", emAnalise));
            lblOsConcluidas.setText(String.format("%02d", concluidas));

            modeloTabela.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            List<OrdemServico> lista = osDAO.listar("Todas");
            for (int i = lista.size() - 1; i >= 0; i--) {
                OrdemServico os = lista.get(i);
                modeloTabela.addRow(new Object[]{
                    "#" + os.getIdOs(),
                    os.getDataEntrada().format(fmt),
                    os.getEquipamento().getCliente().getNomeCompleto(),
                    os.getEquipamento().getTipo() + " (" + os.getEquipamento().getPlacaMae() + ")",
                    os.getStatusOs()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados do MySQL:\n" + ex.getMessage(), "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }
}