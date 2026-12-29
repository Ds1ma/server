package folderForServers;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class ClientWindow extends JFrame implements ActionListener, TCPConnectionListener {

    private static final String IP_ADDR = "26.212.158.178";
    private static final int PORT = 4545;
    private static final int WIDTH = 600;
    private static final int HEIGHT = 400;
    private static final Color[] USER_COLORS = {
            new Color(41, 98, 255),
            new Color(46, 125, 50),
            new Color(230, 81, 0),
            new Color(106, 27, 154),
            new Color(0, 137, 123),
            new Color(198, 40, 40),
            new Color(173, 20, 87)
    };
    private static final Color BG_PANEL = new Color(240, 244, 248);
    private static final Color BG_LOG = new Color(250, 250, 252);
    private static final Color ACCENT = new Color(63, 81, 181);
    private static final Color SYSTEM_MSG = new Color(120, 120, 120);
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientWindow());
    }
    private final JTextPane log = new JTextPane();
    private final StyledDocument doc = log.getStyledDocument();

    private final JTextField fieldNickname = new JTextField("Даниил");
    private final JTextField fieldInput = new JTextField();
    private final JButton btnSend = new JButton("Отправить");

    private TCPConnection connection;

    private ClientWindow() {
        setTitle("Мессенджер DEN");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setAlwaysOnTop(true);

        JPanel northPanel = new JPanel(new BorderLayout(8, 0));
        northPanel.setBackground(BG_PANEL);
        northPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JLabel lblNick = new JLabel("Никнейм:");
        lblNick.setFont(new Font("Segoe UI", Font.BOLD, 13));
        northPanel.add(lblNick, BorderLayout.WEST);
        fieldNickname.setPreferredSize(new Dimension(0, 32));
        fieldNickname.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        northPanel.add(fieldNickname, BorderLayout.CENTER);
        add(northPanel, BorderLayout.NORTH);

        log.setEditable(false);
        log.setBackground(BG_LOG);
        log.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(new JScrollPane(log), BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout(8, 0));
        southPanel.setBackground(BG_PANEL);
        southPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        fieldInput.setPreferredSize(new Dimension(0, 36));
        fieldInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        southPanel.add(fieldInput, BorderLayout.CENTER);
        btnSend.setBackground(ACCENT);
        btnSend.setForeground(Color.WHITE);
        btnSend.setFocusPainted(false);
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSend.setCursor(new Cursor(Cursor.HAND_CURSOR));
        southPanel.add(btnSend, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);
        fieldInput.addActionListener(this);
        btnSend.addActionListener(this);
        setVisible(true);
        try {
            connection = new TCPConnection(this, IP_ADDR, PORT);
        } catch (IOException e) {
            appendToLog("Connection exception: " + e, SYSTEM_MSG);
        }
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        String msg = fieldInput.getText();
        if (msg.equals("")) return;
        fieldInput.setText(null);
        connection.sendString(fieldNickname.getText() + ": " + msg);
    }
    @Override
    public void onConnectionReady(TCPConnection tcpConnection) {
        appendToLog("Connection ready...", SYSTEM_MSG);
        connection.sendString(fieldNickname.getText());
    }
    @Override
    public void onReceiveString(TCPConnection tcpConnection, String value) {
        // Парсим "Ник: сообщение" → определяем цвет по нику
        int sep = value.indexOf(": ");
        if (sep > 0) {
            String nickname = value.substring(0, sep);
            appendToLog(value, getColorForNickname(nickname));
        } else {
            // Системное сообщение (подключился / отключился)
            appendToLog(value, SYSTEM_MSG);
        }
    }
    @Override
    public void onDisconnect(TCPConnection tcpConnection) {
        appendToLog("Connection close", SYSTEM_MSG);
    }

    @Override
    public void onException(TCPConnection tcpConnection, IOException e) {
        appendToLog("Connection exception: " + e, SYSTEM_MSG);
    }
    
    private Color getColorForNickname(String nickname) {
        int hash = Math.abs(nickname.hashCode());
        return USER_COLORS[hash % USER_COLORS.length];
    }
    private synchronized void appendToLog(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            Style style = log.addStyle("s", null);
            StyleConstants.setForeground(style, color);
            try {
                doc.insertString(doc.getLength(), text + "\n", style);
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }
