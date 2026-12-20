import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;

public class Theme {
    public static final Color BG_TOP = new Color(0xFFF6FA);
    public static final Color BG_BOTTOM = new Color(0xF7D6E4);
    public static final Color CARD = new Color(0xFFFDFE);
    public static final Color PINK = new Color(0xF3B6CE);
    public static final Color PINK_SOFT = new Color(0xFBE4EE);
    public static final Color PINK_DEEP = new Color(0xE78BB0);
    public static final Color ACCENT = new Color(0xD63384);
    public static final Color ACCENT_DARK = new Color(0xAD2569);
    public static final Color TEXT = new Color(0x3B2233);
    public static final Color MUTED = new Color(0x8B6B7D);
    public static final Color BORDER = new Color(0xECC6D7);
    public static final Color GRAY = new Color(0x8A8A8F);
    public static final Color DANGER = new Color(0xC0395B);
    public static final Color SUCCESS = new Color(0x3E8E6E);

    public static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    public static BufferedImage loadImage(String path, int size) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                file = new File("Mysql And Thread", path);
            }
            BufferedImage raw = ImageIO.read(file);
            if (raw == null) {
                return null;
            }
            BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = scaled.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(raw, 0, 0, size, size, null);
            g.dispose();
            return scaled;
        } catch (IOException e) {
            return null;
        }
    }

    public static ImageIcon loadIcon(String path, int size) {
        BufferedImage image = loadImage(path, size);
        return image == null ? null : new ImageIcon(image);
    }

    public static void applyAppIcon(Window window) {
        BufferedImage icon = loadImage("assets/icon.jpg", 128);
        if (icon != null) {
            window.setIconImage(icon);
        }
    }

    public static void styleField(JTextField field) {
        field.setFont(font(Font.PLAIN, 15));
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(ACCENT);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 1, 14),
                new EmptyBorder(8, 12, 8, 12)));
    }

    public static void styleTable(JTable table) {
        table.setFont(font(Font.PLAIN, 14));
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setSelectionBackground(PINK);
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(0xF4DCE7));
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        JTableHeader header = table.getTableHeader();
        header.setFont(font(Font.BOLD, 13));
        header.setBackground(PINK_SOFT);
        header.setForeground(TEXT);
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
    }

    public static void styleCheckBox(JCheckBox box) {
        box.setFont(font(Font.PLAIN, 13));
        box.setForeground(TEXT);
        box.setOpaque(false);
        box.setFocusPainted(false);
        box.setCursor(new Cursor(Cursor.HAND_CURSOR));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public static JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(font(Font.BOLD, 13));
        b.setForeground(ACCENT);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    public static class GradientPanel extends JPanel {
        public GradientPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOTTOM));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class CardPanel extends JPanel {
        private final int radius;

        public CardPanel(LayoutManager layout) {
            super(layout);
            this.radius = 24;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundPanel extends JPanel {
        private final Color bg;
        private final int radius;

        public RoundPanel(LayoutManager layout, Color bg, int radius) {
            super(layout);
            this.bg = bg;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;

        public RoundedBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            float inset = thickness / 2f;
            g2.draw(new RoundRectangle2D.Float(x + inset, y + inset,
                    width - thickness, height - thickness, radius, radius));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(0, 0, 0, 0);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(0, 0, 0, 0);
            return insets;
        }
    }

    public static class RoundButton extends JButton {
        private final Color base;
        private final Color fg;
        private final Color hover;
        private final Color pressed;

        public RoundButton(String text, Color base, Color fg) {
            super(text);
            this.base = base;
            this.fg = fg;
            this.hover = base.brighter();
            this.pressed = base.darker();
            setForeground(fg);
            setFont(font(Font.BOLD, 14));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 18, 10, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = base;
            if (!isEnabled()) {
                fill = new Color(base.getRed(), base.getGreen(), base.getBlue(), 95);
            } else if (getModel().isPressed()) {
                fill = pressed;
            } else if (getModel().isRollover()) {
                fill = hover;
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            g2.dispose();
            if (isEnabled()) {
                setForeground(fg);
            } else {
                setForeground(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 170));
            }
            super.paintComponent(g);
        }
    }
}
