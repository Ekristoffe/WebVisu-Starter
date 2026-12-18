

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.List;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;

/**
 *
 * @author Christophe ICARD
 */
public class KeyStoreUtils {
  
    public static final String BEGIN_CERT = "-----BEGIN CERTIFICATE-----";
    public static final String END_CERT = "-----END CERTIFICATE-----";
    // ...
    
    public static void extractPublicCert(String host, int port, String savePemToFilePath)
      throws GeneralSecurityException, IOException {
        
        // Create a trust manager that does not validate certificate chains
       //TrustManager[] allTrustManagers = buildAllTrustManagers(savePemToFilePath);
        
        // Install the all trust managers
        SSLContext sc = SSLContext.getInstance("SSL");
       // sc.init(null, allTrustManagers, new SecureRandom());
        
        // Open socket, handshake, get certs
        SSLSocket socket = (SSLSocket) sc.getSocketFactory().createSocket(host, port);
        socket.startHandshake();
        Certificate[] certs = socket.getSession().getPeerCertificates();
        
        writePemCertificate(savePemToFilePath, certs[0].getEncoded());
    }
    
    public static void createKeyStore(List<String> certFilesPaths, String keyStorePath, String keyStorePasswd)
      throws KeyStoreException, NoSuchAlgorithmException, CertificateException, IOException {

        KeyStore keyStore = KeyStore.getInstance("JKS");
        keyStore.load(null, null);

        for (String certFile : certFilesPaths) {
            try (FileInputStream certificateStream = new FileInputStream(new File(certFile))) {
                while (certificateStream.available() > 0) {
                    Certificate certificate = CertificateFactory.getInstance("X.509").generateCertificate(certificateStream);
                    keyStore.setCertificateEntry(certFile, certificate);
                }
            }
        }

        keyStore.store(new FileOutputStream(keyStorePath), keyStorePasswd.toCharArray());
    }
    
    private static void writePemCertificate(String savePemToFilePath, byte[] rawCertificate) throws IOException {
        // New line every 64 bytes
        Encoder base64Encoder = Base64.getMimeEncoder(64, System.lineSeparator().getBytes());

        try (FileOutputStream out = new FileOutputStream(savePemToFilePath)) {
            out.write(BEGIN_CERT.getBytes());
            out.write(System.lineSeparator().getBytes());
            out.write(base64Encoder.encode(rawCertificate));
            out.write(System.lineSeparator().getBytes());
            out.write(END_CERT.getBytes());
            out.write(System.lineSeparator().getBytes());
        }
    }
    
    // ...  
}
