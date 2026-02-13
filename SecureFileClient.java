import javax.swing.*;
import java.io.*;
import java.net.Socket;
import java.security.PublicKey;
import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class SecureFileClient extends SwingWorker<Void, String> {

    private JTextArea statusArea;
    private JProgressBar progressBar;
    private JButton sendButton;
    
    private String serverIp;
    private int port;
    private File file;

    public SecureFileClient(JTextArea statusArea, JProgressBar progressBar) {
        this.statusArea = statusArea;
        this.progressBar = progressBar;
    }

    public void sendFile(String serverIp, int port, File file, JButton sendButton) {
        this.serverIp = serverIp;
        this.port = port;
        this.file = file;
        this.sendButton = sendButton;
        
        sendButton.setEnabled(false);
        statusArea.setText("");
        progressBar.setValue(0);
        
        execute();
    }

    @Override
    protected Void doInBackground() throws Exception {
        try (Socket socket = new Socket(serverIp, port);
             ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {
            
            publish("Connected to server...");

            PublicKey rsaPublic = (PublicKey) ois.readObject();
            publish("Received server public key.");

            SecretKey aesKey = CryptoUtils.generateAesKey();
            publish("Generated AES-256 key.");

            byte[] wrappedAesKey = CryptoUtils.wrapAesKey(aesKey, rsaPublic);

            oos.writeObject(wrappedAesKey);
            publish("Sent encrypted AES key.");

            oos.writeUTF(file.getName());
            
            Cipher aesCipher = CryptoUtils.getAesCipher(Cipher.ENCRYPT_MODE, aesKey);
            CipherOutputStream cos = new CipherOutputStream(oos, aesCipher);

            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                long totalBytesRead = 0;
                long fileSize = file.length();
                
                publish("Encrypting and sending file: " + file.getName());
                
                while ((bytesRead = fis.read(buffer)) != -1) {
                    cos.write(buffer, 0, bytesRead);
                    totalBytesRead += bytesRead;
                    
                    int progress = (int) ((totalBytesRead * 100) / fileSize);
                    setProgress(progress);
                }
            }
            
            cos.flush();
            cos.close();
            
            publish("File sent successfully.");

        }
        return null;
    }

    @Override
    protected void process(List<String> chunks) {
        for (String message : chunks) {
            statusArea.append(message + "\n");
        }
    }
    
    @Override
    protected void done() {
        sendButton.setEnabled(true);
        try {
            get();
            progressBar.setValue(100);
        } catch (Exception e) {
            statusArea.append("Error: " + e.getMessage() + "\n");
            e.printStackTrace();
        }
    }
}