import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class Theme {
    public static final Color NAVY = new Color(23, 43, 78);
    public static final Color SIDEBAR_CARD = new Color(33, 58, 102);
    public static final Color BACKGROUND = new Color(241, 245, 252);
    public static final Color BLUE = new Color(40, 100, 232);
    public static final Color BLUE_HOVER = new Color(30, 82, 200);
    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color SUBTITLE_LIGHT = new Color(220, 230, 245);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color ROW_ALT = new Color(248, 250, 253);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color WARNING = new Color(217, 119, 6);

    public static final String FONT_FAMILY = "Segoe UI";

    private Theme() {}

    public static JPanel createLogoBox(int width, int height) {
        ImageIcon rawIcon = new ImageIcon("assets/logo.png");
        Image scaled = rawIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaled));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setMaximumSize(new Dimension(width, height + 10));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(logoLabel);
        return box;
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));

        btn.putClientProperty("baseBg", bg);
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                Color base = (Color) btn.getClientProperty("baseBg");
                if (base != null) {
                    btn.setBackground(base.darker());
                    btn.repaint();
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                Color base = (Color) btn.getClientProperty("baseBg");
                if (base != null) {
                    btn.setBackground(base);
                    btn.repaint();
                }
            }
        });
        return btn;
    }

    public static void setButtonBaseColor(JButton btn, Color color) {
        if (btn == null) {
            return;
        }
        btn.putClientProperty("baseBg", color);
        btn.setBackground(color);
        btn.repaint();
    }

    public static JPanel createRoundedCard(int radius) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.dispose();
            }
        };
        panel.setBackground(Color.WHITE);
        panel.setOpaque(false);
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(NAVY);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(NAVY);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    c.setForeground(TEXT);
                }
                return c;
            }
        });
    }
}