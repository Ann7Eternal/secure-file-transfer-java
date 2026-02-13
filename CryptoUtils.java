import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;

public class CryptoUtils {

    public static KeyPair generateRsaKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    public static SecretKey generateAesKey() throws NoSuchAlgorithmException {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256); // AES-256
        return generator.generateKey();
    }

    public static byte[] wrapAesKey(SecretKey aesKey, PublicKey rsaPublicKey) 
            throws Exception {
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        rsaCipher.init(Cipher.WRAP_MODE, rsaPublicKey);
        return rsaCipher.wrap(aesKey);
    }

    public static SecretKey unwrapAesKey(byte[] wrappedKey, PrivateKey rsaPrivateKey) 
            throws Exception {
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        rsaCipher.init(Cipher.UNWRAP_MODE, rsaPrivateKey);
        return (SecretKey) rsaCipher.unwrap(wrappedKey, "AES", Cipher.SECRET_KEY);
    }

    public static Cipher getAesCipher(int mode, SecretKey aesKey) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(mode, aesKey);
        return cipher;
    }
}