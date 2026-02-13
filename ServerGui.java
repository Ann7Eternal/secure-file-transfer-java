import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ServerGui {
    private JTextArea logArea;
    private JTextField portField;
    private JButton startButton;
    private SecureFileServer server;

    public ServerGui() {
        JFrame frame = new JFrame("Secure File Transfer - Server");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout());
        
        topPanel.add(new JLabel("Port:"));
        portField = new JTextField("8080", 5);
        topPanel.add(portField);

        startButton = new JButton("Start Server");
        topPanel.add(startButton);
        
        frame.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        
        JTextField statusField = new JTextField("Server is idle");
        statusField.setEditable(false);
        centerPanel.add(statusField, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        frame.add(centerPanel, BorderLayout.CENTER);
        
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int port = Integer.parseInt(portField.getText());
                    
                    server = new SecureFileServer(logArea, statusField);
                    server.start(port);
                    
                    startButton.setEnabled(false);
                    portField.setEnabled(false);
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Invalid port number.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ServerGui::new);
    }
}