package view;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class UIStyle {

    // Paleta de Cores definida na Etapa 2 (Figma)
    public static final Color COR_SIDEBAR = new Color(0x1E, 0x29, 0x3B);
    public static final Color COR_PRIMARIA = new Color(0x25, 0x63, 0xEB);
    public static final Color COR_SECUNDARIA = new Color(0x4F, 0x46, 0xE5);
    public static final Color COR_FUNDO = new Color(0xF1, 0xF5, 0xF9);
    public static final Color COR_CARD = Color.WHITE;
    public static final Color COR_TEXTO = new Color(0x0F, 0x17, 0x2A);
    public static final Color COR_TEXTO_SEC = new Color(0x64, 0x74, 0x8B);
    public static final Color COR_BORDA = new Color(0xCB, 0xD5, 0xE1);
    public static final Color COR_DESABILITADO = new Color(0xE2, 0xE8, 0xF0);
    public static final Color COR_PERIGO = new Color(0xDC, 0x26, 0x26);

    // Cores das Etiquetas de Status
    public static final Color STATUS_ANALISE_BG = new Color(0xFE, 0xF3, 0xC7);
    public static final Color STATUS_ANALISE_FG = new Color(0xB4, 0x53, 0x09);
    public static final Color STATUS_ANDAMENTO_BG = new Color(0xDB, 0xEA, 0xFE);
    public static final Color STATUS_ANDAMENTO_FG = new Color(0x1D, 0x4E, 0xD8);
    public static final Color STATUS_CONCLUIDO_BG = new Color(0xCC, 0xFB, 0xF1);
    public static final Color STATUS_CONCLUIDO_FG = new Color(0x0F, 0x76, 0x6E);

    // Tipografia
    public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_SECAO = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONTE_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONTE_INPUT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_BOTAO = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONTE_KPI = new Font("Segoe UI", Font.BOLD, 28);

    public static JPanel criarCard() {
        JPanel card = new JPanel();
        card.setBackground(COR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COR_BORDA, 1, true),
                new EmptyBorder(18, 22, 18, 22)
        ));
        return card;
    }

    public static JLabel criarLabelCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONTE_LABEL);
        lbl.setForeground(COR_TEXTO);
        return lbl;
    }

    public static JTextField criarCampoTexto(boolean editavel) {
        JTextField txt = new JTextField();
        txt.setFont(FONTE_INPUT);
        txt.setForeground(COR_TEXTO);
        txt.setEditable(editavel);
        txt.setBackground(editavel ? COR_CARD : COR_DESABILITADO);
        txt.setPreferredSize(new Dimension(120, 36));

        Border bordaNormal = BorderFactory.createCompoundBorder(
                new LineBorder(COR_BORDA, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        );
        Border bordaFoco = BorderFactory.createCompoundBorder(
                new LineBorder(COR_PRIMARIA, 2, true),
                new EmptyBorder(5, 9, 5, 9)
        );

        txt.setBorder(bordaNormal);
        if (editavel) {
            txt.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    txt.setBorder(bordaFoco);
                }

                @Override
                public void focusLost(FocusEvent e) {
                    txt.setBorder(bordaNormal);
                }
            });
        }
        return txt;
    }

    public static JButton criarBotao(String texto, Color fundo, Color textoCor) {
        JButton btn = new JButton(texto);
        btn.setFont(FONTE_BOTAO);
        btn.setBackground(fundo);
        btn.setForeground(textoCor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 36));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static DefaultTableModel criarModeloTabela(String[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setFont(FONTE_INPUT);
        tabela.setForeground(COR_TEXTO);
        tabela.setRowHeight(32);
        tabela.setShowVerticalLines(false);
        tabela.setGridColor(new Color(0xE2, 0xE8, 0xF0));
        tabela.setSelectionBackground(new Color(0xDB, 0xEA, 0xFE));
        tabela.setSelectionForeground(COR_TEXTO);
        tabela.getTableHeader().setFont(FONTE_LABEL);
        tabela.getTableHeader().setBackground(COR_FUNDO);
        tabela.getTableHeader().setForeground(COR_TEXTO);
        tabela.getTableHeader().setPreferredSize(new Dimension(100, 34));
    }

    public static void aplicarRendererStatus(TableColumn coluna) {
        coluna.setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
                wrapper.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);

                String status = value != null ? value.toString() : "";
                JLabel badge = new JLabel(status);
                badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
                badge.setOpaque(true);
                badge.setBorder(new EmptyBorder(3, 10, 3, 10));

                if (status.equalsIgnoreCase("Em Análise")) {
                    badge.setBackground(STATUS_ANALISE_BG);
                    badge.setForeground(STATUS_ANALISE_FG);
                } else if (status.equalsIgnoreCase("Em Andamento")) {
                    badge.setBackground(STATUS_ANDAMENTO_BG);
                    badge.setForeground(STATUS_ANDAMENTO_FG);
                } else {
                    badge.setBackground(STATUS_CONCLUIDO_BG);
                    badge.setForeground(STATUS_CONCLUIDO_FG);
                }

                wrapper.add(badge);
                return wrapper;
            }
        });
    }
}