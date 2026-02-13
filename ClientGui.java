import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class ClientGui {
    private JTextField fileField;
    private JTextField ipField;
    private JTextField portField;
    private JProgressBar progressBar;
    private JTextArea statusArea;
    private JButton sendButton;
    private File selectedFile;

    public ClientGui() {
        JFrame frame = new JFrame("Secure File Transfer - Client");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        frame.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        frame.add(new JLabel("Select File"), gbc);
        
        fileField = new JTextField(20);
        fileField.setEditable(false);
        gbc.gridx = 1; gbc.gridwidth = 2;
        frame.add(fileField, gbc);

        JButton browseButton = new JButton("Browse");
        gbc.gridx = 3; gbc.gridwidth = 1;
        frame.add(browseButton, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        frame.add(new JLabel("Encryption Algorithm"), gbc);
        
        JComboBox<String> algoBox = new JComboBox<>(new String[]{"AES-256"});
        algoBox.setEnabled(false);
        gbc.gridx = 1; gbc.gridwidth = 3;
        frame.add(algoBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        frame.add(new JLabel("Server IP"), gbc);
        
        ipField = new JTextField("127.0.0.1", 15);
        gbc.gridx = 1; gbc.gridwidth = 1;
        frame.add(ipField, gbc);

        portField = new JTextField("8080", 5);
        gbc.gridx = 2; gbc.gridwidth = 1;
        frame.add(portField, gbc);

        sendButton = new JButton("Send File");
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 2;
        frame.add(sendButton, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        frame.add(new JLabel("Progress"), gbc);
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        gbc.gridx = 1; gbc.gridwidth = 3;
        frame.add(progressBar, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        frame.add(new JLabel("Status"), gbc);
        
        statusArea = new JTextArea(5, 30);
        statusArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(statusArea);
        gbc.gridx = 1; gbc.gridy = 5; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        frame.add(scrollPane, gbc);
        
        browseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                    selectedFile = fileChooser.getSelectedFile();
                    fileField.setText(selectedFile.getName());
                }
            }
        });
        
        sendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedFile == null) {
                    JOptionPane.showMessageDialog(frame, "Please select a file first.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                try {
                    String ip = ipField.getText();
                    int port = Integer.parseInt(portField.getText());
                    
                    SecureFileClient client = new SecureFileClient(statusArea, progressBar);
                    client.sendFile(ip, port, selectedFile, sendButton);
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Invalid port number.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClientGui::new);
    }
}