/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.modernchatapp;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

// ==================== ARCHITECTURE LAYER: MODEL ====================
class ChatRequest {
    private final String id;
    private final String buyerMessage;
    private final List<Bubble> placeholders = new ArrayList<>(3);
    
    public ChatRequest(String id, String message) {
        this.id = id;
        this.buyerMessage = message;
    }
    public String getId() { return id; }
    public String getMessage() { return buyerMessage; }
    public List<Bubble> getPlaceholders() { return placeholders; }
    public void addPlaceholder(Bubble b) { placeholders.add(b); }
}

// ==================== ARCHITECTURE LAYER: CONTROLLER (MEDIATOR) ====================
interface ChatMediator {
    void onBuyerSendMessage(String message);
    void onSellerSendMessage(String requestId, int formIndex, String message);
}

class ChatController implements ChatMediator {
    private BuyerPanel buyerPanel;
    private SellerPanel sellerPanel;
    private final List<ChatRequest> requests = new ArrayList<>();
    private int reqCounter = 0;

    public void registerPanels(BuyerPanel b, SellerPanel s) {
        this.buyerPanel = b;
        this.sellerPanel = s;
    }

    @Override
    public void onBuyerSendMessage(String message) {
        if (message.trim().isEmpty()) return;
        
        ChatRequest req = new ChatRequest("REQ-" + (++reqCounter), message);
        requests.add(req);
        
        buyerPanel.displayNewRequest(req);
        sellerPanel.displayNewRequestForm(req);
    }

    @Override
    public void onSellerSendMessage(String requestId, int formIndex, String message) {
        requests.stream()
            .filter(r -> r.getId().equals(requestId))
            .findFirst()
            .ifPresent(req -> {
                if (formIndex < req.getPlaceholders().size()) {
                    req.getPlaceholders().get(formIndex).updateContent(message, Theme.SELLER_BG);
                }
            });
    }
}

// ==================== ARCHITECTURE LAYER: VIEW (THEME) ====================
class Theme {
    public static final Color BG_START = new Color(224, 231, 255);
    public static final Color BG_END = new Color(207, 250, 254);
    public static final Color CARD_BG = new Color(255, 255, 255, 245);
    public static final Color BUYER_ACCENT = new Color(79, 70, 229);
    public static final Color BUYER_BG = new Color(224, 231, 255);
    public static final Color SELLER_ACCENT = new Color(16, 185, 129);
    public static final Color SELLER_BG = new Color(209, 250, 229);
    public static final Color PLACEHOLDER_BG = new Color(254, 249, 195);
    public static final Color TEXT = new Color(15, 23, 42);
    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
}

// ==================== UI COMPONENTS ====================
class Bubble extends JPanel {
    private JLabel label;
    private Color bgColor;
    private boolean isRight;

    public Bubble(String text, Color bg, boolean right) {
        this.bgColor = bg;
        this.isRight = right;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(4, right ? 60 : 12, 4, right ? 12 : 60));
        setMaximumSize(new Dimension(480, Integer.MAX_VALUE));
        setAlignmentX(right ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);

        label = new JLabel("<html><p style='width:220px;margin:0;line-height:1.4'>" + text + "</p></html>");
        label.setFont(Theme.FONT);
        label.setForeground(Theme.TEXT);
        label.setBorder(new EmptyBorder(10, 14, 10, 14));
        add(label);
    }

    public void updateContent(String text, Color newBg) {
        this.bgColor = newBg;
        label.setText("<html><p style='width:220px;margin:0;line-height:1.4'>" + text + "</p></html>");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0,0,0,20));
        g2.fillRoundRect(isRight?2:0, 3, getWidth()-4, getHeight()-4, 20, 20);
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, getWidth()-4, getHeight()-4, 18, 18);
        g2.dispose();
        super.paintComponent(g);
    }
}

// Template Method Pattern
abstract class BasePanel extends JPanel {
    protected JPanel contentArea;
    protected ChatMediator mediator;
    protected Color accentColor;
    protected String title;

    public BasePanel(ChatMediator m, String title, Color accent) {
        this.mediator = m;
        this.title = title;
        this.accentColor = accent;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        initializeGlassCard();
    }

    private void initializeGlassCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
            }
        };
        card.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(Theme.FONT_BOLD.deriveFont(20f));
        titleLbl.setForeground(accentColor);
        header.add(titleLbl, BorderLayout.CENTER);
        header.setBorder(new EmptyBorder(16, 0, 8, 0));

        contentArea = new JPanel();
        contentArea.setLayout(new BoxLayout(contentArea, BoxLayout.Y_AXIS));
        contentArea.setOpaque(false);
        
        JScrollPane scroll = new JScrollPane(contentArea);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        
        addCustomComponents(card);
        add(card, BorderLayout.CENTER);
    }

    protected abstract void addCustomComponents(JPanel card);

    protected void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollPane sp = (JScrollPane) contentArea.getParent().getParent();
            sp.getVerticalScrollBar().setValue(sp.getVerticalScrollBar().getMaximum());
        });
    }
}

class BuyerPanel extends BasePanel {
    public BuyerPanel(ChatMediator m) {
        super(m, "👤 Buyer Chat", Theme.BUYER_ACCENT);
    }

    @Override
    protected void addCustomComponents(JPanel card) {
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setOpaque(false);
        inputPanel.setBorder(new EmptyBorder(0, 16, 16, 16));

        JTextField field = createModernField("Type a request...");
        JButton send = createFloatingButton(() -> {
            String txt = field.getText().trim();
            if (!txt.isEmpty()) {
                mediator.onBuyerSendMessage(txt);
                field.setText("");
            }
        });

        inputPanel.add(field, BorderLayout.CENTER);
        inputPanel.add(send, BorderLayout.EAST);
        card.add(inputPanel, BorderLayout.SOUTH);
    }

    public void displayNewRequest(ChatRequest req) {
        // Buyer message
        addBubble(req.getMessage(), Theme.BUYER_BG, true);
        
        // 3 Placeholders
        for (int i = 0; i < 3; i++) {
            Bubble ph = new Bubble("⏳ Waiting for seller data " + (i+1) + "...", Theme.PLACEHOLDER_BG, false);
            req.addPlaceholder(ph);
            addBubbleComponent(ph, false);
        }
        scrollToBottom();
    }

    private void addBubbleComponent(Bubble b, boolean right) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setMaximumSize(new Dimension(600, Integer.MAX_VALUE));
        wrap.add(b, right ? BorderLayout.EAST : BorderLayout.WEST);
        contentArea.add(wrap);
        contentArea.add(Box.createVerticalStrut(10));
        contentArea.revalidate();
    }

    private void addBubble(String text, Color bg, boolean right) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setMaximumSize(new Dimension(600, Integer.MAX_VALUE));
        wrap.add(new Bubble(text, bg, right), right ? BorderLayout.EAST : BorderLayout.WEST);
        contentArea.add(wrap);
        contentArea.add(Box.createVerticalStrut(10));
    }

    private JTextField createModernField(String hint) {
        JTextField f = new JTextField(hint);
        f.setFont(Theme.FONT);
        f.setForeground(Theme.TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(12, 16, 12, 16)
        ));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (f.getText().equals(hint)) f.setText("");
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (f.getText().isEmpty()) f.setText(hint);
            }
        });
        return f;
    }

    private JButton createFloatingButton(Runnable action) {
        JButton b = new JButton("➤") {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BUYER_ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(getFont().deriveFont(Font.BOLD, 16f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("➤", (getWidth()-fm.stringWidth("➤"))/2+1, (getHeight()+fm.getAscent())/2-3);
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(44, 44));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }
}

class SellerPanel extends BasePanel {
    private final JLabel hintLabel;
    
    public SellerPanel(ChatMediator m) {
        super(m, "🏪 Seller Dashboard", Theme.SELLER_ACCENT);
        hintLabel = new JLabel("No active requests yet...", SwingConstants.CENTER);
        hintLabel.setFont(Theme.FONT_SMALL);
        hintLabel.setForeground(new Color(150, 150, 150));
        contentArea.add(hintLabel);
    }

    @Override
    protected void addCustomComponents(JPanel card) {
        // All dynamic content is handled in displayNewRequestForm
    }

    public void displayNewRequestForm(ChatRequest req) {
        // Remove hint on first request
        if (hintLabel.getParent() == contentArea) {
            contentArea.remove(hintLabel);
        }
        
        // Create persistent request card
        JPanel reqCard = createRequestCard(req);
        contentArea.add(reqCard);
        contentArea.add(Box.createVerticalStrut(16));
        
        contentArea.revalidate();
        contentArea.repaint();
        scrollToBottom();
    }

    private JPanel createRequestCard(ChatRequest req) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(true);
        card.setBackground(new Color(250, 250, 252));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 240), 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Header with ID
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel idLabel = new JLabel(req.getId());
        idLabel.setFont(Theme.FONT_SMALL);
        idLabel.setForeground(new Color(100, 100, 100));
        JLabel msgLabel = new JLabel("<html><b>" + req.getMessage() + "</b></html>");
        msgLabel.setFont(Theme.FONT_BOLD);
        msgLabel.setForeground(Theme.TEXT);
        
        header.add(idLabel, BorderLayout.NORTH);
        header.add(msgLabel, BorderLayout.CENTER);
        header.setBorder(new EmptyBorder(0, 0, 12, 0));
        
        card.add(header);
        card.add(Box.createVerticalStrut(8));

        // 3 Forms - each can be filled independently
        for (int i = 0; i < 3; i++) {
            card.add(createFormRow(req.getId(), i));
            if (i < 2) card.add(Box.createVerticalStrut(10));
        }
        
        return card;
    }

    private JPanel createFormRow(String reqId, int formIdx) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel label = new JLabel("Form " + (formIdx + 1));
        label.setFont(Theme.FONT_SMALL);
        label.setForeground(new Color(100, 100, 100));
        label.setPreferredSize(new Dimension(50, 30));

        JTextField field = new JTextField();
        field.setFont(Theme.FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));

        final JButton[] btnHolder = new JButton[1];
        btnHolder[0] = new JButton("➤") {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? Theme.SELLER_ACCENT : new Color(200, 200, 200));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("➤", (getWidth()-fm.stringWidth("➤"))/2+1, (getHeight()+fm.getAscent())/2-2);
                g2.dispose();
            }
        };
        
        JButton sendBtn = btnHolder[0];
        sendBtn.setPreferredSize(new Dimension(36, 36));
        sendBtn.setBorderPainted(false);
        sendBtn.setContentAreaFilled(false);
        sendBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        sendBtn.addActionListener(e -> {
            String txt = field.getText().trim();
            if (!txt.isEmpty()) {
                mediator.onSellerSendMessage(reqId, formIdx, txt);
                field.setEnabled(false);
                sendBtn.setEnabled(false);
                field.setBackground(new Color(240, 255, 244));
            }
        });

        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        row.add(sendBtn, BorderLayout.EAST);
        return row;
    }
}

// ==================== ENTRY POINT ====================
public class ModernChatApp extends JFrame {
    public ModernChatApp() {
        setTitle("Multi-Session Chat System");
        setSize(1100, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setContentPane(new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, Theme.BG_START, getWidth(), getHeight(), Theme.BG_END);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        });

        ChatController ctrl = new ChatController();
        BuyerPanel buyer = new BuyerPanel(ctrl);
        SellerPanel seller = new SellerPanel(ctrl);
        ctrl.registerPanels(buyer, seller);

        getContentPane().setLayout(new GridLayout(1, 2, 24, 0));
        add(buyer);
        add(seller);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new ModernChatApp().setVisible(true));
    }
}