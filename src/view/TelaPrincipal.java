package view;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TelaPrincipal extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel painelConteudo;
    private final Map<String, JButton> botoesMenu = new LinkedHashMap<>();

    private final PainelInicio painelInicio;
    private final PainelClientes painelClientes;
    private final PainelEquipamentos painelEquipamentos;
    private final PainelOrdensServico painelOs;

    public TelaPrincipal() {
        setTitle("TechLaudo — Gestão de Assistência Técnica de Informática");
        setSize(1280, 720);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Barra Lateral Esquerda (240px)
        JPanel sidebar = criarSidebar();
        add(sidebar, BorderLayout.WEST);

        // Área de Conteúdo Dinâmico (CardLayout)
        cardLayout = new CardLayout();
        painelConteudo = new JPanel(cardLayout);
        painelConteudo.setBackground(UIStyle.COR_FUNDO);

        painelInicio = new PainelInicio(this);
        painelClientes = new PainelClientes();
        painelEquipamentos = new PainelEquipamentos();
        painelOs = new PainelOrdensServico();

        painelConteudo.add(painelInicio, "INICIO");
        painelConteudo.add(painelClientes, "CLIENTES");
        painelConteudo.add(painelEquipamentos, "EQUIPAMENTOS");
        painelConteudo.add(painelOs, "OS");

        add(painelConteudo, BorderLayout.CENTER);

        navegarPara("INICIO");
    }

    private JPanel criarSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UIStyle.COR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 720));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        // Identidade do Sistema no topo da Sidebar
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);

        JLabel lblLogo = new JLabel("TechLaudo");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Assistência TI");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(UIStyle.COR_BORDA);

        brand.add(lblLogo);
        brand.add(Box.createVerticalStrut(2));
        brand.add(lblSub);
        brand.add(Box.createVerticalStrut(28));

        // Botões de Navegação
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);

        adicionarItemMenu(menu, "INICIO", "Início");
        adicionarItemMenu(menu, "CLIENTES", "Clientes");
        adicionarItemMenu(menu, "EQUIPAMENTOS", "Equipamentos");
        adicionarItemMenu(menu, "OS", "Ordens de OS");

        JPanel topoSidebar = new JPanel(new BorderLayout());
        topoSidebar.setOpaque(false);
        topoSidebar.add(brand, BorderLayout.NORTH);
        topoSidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(topoSidebar, BorderLayout.NORTH);

        // Rodapé da Sidebar
        JLabel lblPerfil = new JLabel("Perfil: Técnico");
        lblPerfil.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPerfil.setForeground(Color.WHITE);
        sidebar.add(lblPerfil, BorderLayout.SOUTH);

        return sidebar;
    }

    private void adicionarItemMenu(JPanel container, String chave, String rotulo) {
        JButton btn = new JButton(rotulo);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(208, 42));
        btn.setPreferredSize(new Dimension(208, 42));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.addActionListener(e -> navegarPara(chave));

        botoesMenu.put(chave, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(8));
    }

    public final void navegarPara(String tela) {
        // Atualiza dados da tela destino antes de exibir
        switch (tela) {
            case "INICIO":
                painelInicio.atualizarDados();
                break;
            case "CLIENTES":
                painelClientes.atualizarDados("");
                break;
            case "EQUIPAMENTOS":
                painelEquipamentos.atualizarDados();
                break;
            case "OS":
                painelOs.atualizarDados();
                break;
        }

        // Destaca o botão ativo no menu lateral
        for (Map.Entry<String, JButton> entry : botoesMenu.entrySet()) {
            JButton b = entry.getValue();
            if (entry.getKey().equals(tela)) {
                b.setBackground(UIStyle.COR_PRIMARIA);
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(UIStyle.COR_SIDEBAR);
                b.setForeground(UIStyle.COR_BORDA);
            }
        }

        cardLayout.show(painelConteudo, tela);
    }
}