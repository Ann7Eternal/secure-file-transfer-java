import javax.swing.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.SecretKey;

public class SecureFileServer {
    private JTextArea logArea;
    private JTextField statusField;
    private PrivateKey rsaPrivate;
    private PublicKey rsaPublic;

    public SecureFileServer(JTextArea logArea, JTextField statusField) {
        this.logArea = logArea;
        this.statusField = statusField;
        try {
            KeyPair rsaKeyPair = CryptoUtils.generateRsaKeyPair();
            this.rsaPrivate = rsaKeyPair.getPrivate();
            this.rsaPublic = rsaKeyPair.getPublic();
            log("RSA keys generated.");
        } catch (Exception e) {
            log("Failed to generate keys: " + e.getMessage());
        }
    }

    public void start(int port) {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                log("Server is listening on port " + port);
                status("Server is listening");

                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    log("Client connected: " + clientSocket.getInetAddress());
                    new ClientHandler(clientSocket).start();
                }
            } catch (IOException e) {
                log("Server Error: " + e.getMessage());
                status("Error: " + e.getMessage());
            }
        }).start();
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }
    private void status(String message) {
        SwingUtilities.invokeLater(() -> statusField.setText(message));
    }

    class ClientHandler extends Thread {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {

                oos.writeObject(rsaPublic);
                log("Sent public key to client.");

                byte[] wrappedAesKey = (byte[]) ois.readObject();

                SecretKey aesKey = CryptoUtils.unwrapAesKey(wrappedAesKey, rsaPrivate);
                log("Received and unwrapped AES key.");

                String filename = ois.readUTF();
                log("Receiving file: " + filename);
                status("Receiving file: " + filename);

                Cipher aesCipher = CryptoUtils.getAesCipher(Cipher.DECRYPT_MODE, aesKey);
                CipherInputStream cis = new CipherInputStream(ois, aesCipher);
                
                String outputFilename = "received_" + filename;
                try (FileOutputStream fos = new FileOutputStream(outputFilename)) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = cis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                }
                
                log("File " + outputFilename + " received and decrypted.");
                status("File " + outputFilename + " received.");

            } catch (Exception e) {
                log("Client Handler Error: " + e.getMessage());
                e.printStackTrace();
            } finally {
                try {
                    socket.close();
                } catch (IOException e) { /* ... */ }
            }
        }
    }
}