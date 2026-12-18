package WebVisuClass;

import Admin.AdminLauncher;

//import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
//import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.UnknownHostException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
//import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateParsingException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
//import java.util.Objects;
//import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
//import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/**
 *
 * @author Christophe ICARD
 */
public class HTTP_HTTPs {

    private static final String KEY_STORE_PASS = "changeit";
    //private static final String KEY_STORE_FILE = "webVisuKeyStore.jks";
    private static final String CA_FILE = "ca-cert.pem";
    //private String javaHome = System.getProperty("java.home");
    //private static final String GLOBAL_KEY_STORE_FILE = "%JAVA_HOME%jre\\lib\\security\\cacerts";
    private static KeyStore ksKeyStore;
    private static SavingTrustManager stmSavingTrustManager;
    private static X509TrustManager tmTrustManager;
    
    // Author: AndreasSterbenz: InstallCertJFrame.java
    // Created on 22 September 2008, 13:21
    // Edit: Christophe ICARD
    private static final char[] HEXDIGITS = "0123456789ABCDEF".toCharArray();

    // Author: AndreasSterbenz: InstallCertJFrame.java
    // Created on 22 September 2008, 13:21
    // Edit: Christophe ICARD
    private static String toHexString(byte[] bInput) {
        StringBuilder _sbHexByte = new StringBuilder(bInput.length * 3);
        int _iIndex = 0;
        int _iByte = 0;
        for (_iIndex = 0; _iIndex < bInput.length; _iIndex++) {
            _iByte = (int) bInput[_iIndex] & 0xFF;
            _sbHexByte.append(HEXDIGITS[_iByte >> 4]);
            _sbHexByte.append(HEXDIGITS[_iByte & 15]);
            _sbHexByte.append(' ');
        }
        return _sbHexByte.toString();
    }

    // Author: AndreasSterbenz: InstallCertJFrame.java
    // Created on 22 September 2008, 13:21
    // Edit: Christophe ICARD
    /*
    public static void importCertificates(String host, X509Certificate cert) {
        String alias = host;
        OutputStream out = null;
        try {
            ksKeyStore.setCertificateEntry(alias, cert);
            out = new BufferedOutputStream(new FileOutputStream(KEY_STORE_FILE));
            ksKeyStore.store(out, KEY_STORE_PASS.toCharArray());
            out.close();
        } catch (FileNotFoundException ex) {
            AppLogger.severe(ex.toString(), ex);
        } catch (KeyStoreException | NoSuchAlgorithmException | CertificateException | IOException ex) {
            AppLogger.severe(ex.toString(), ex);
        } finally {
            if (out != null) {
                try {
                    out.flush();
                    try {
                        out.close();
                    } catch (IOException ex) {
                        AppLogger.severe(ex.toString(), ex);
                    }
                } catch (IOException ex) {
                    AppLogger.severe(ex.toString(), ex);
                }
            }
        }
        AppLogger.info("Added certificate to keystore ''{0}'' using alias ''{1}''", new Object[]{KEY_STORE_FILE, alias});
    }
    */
    
    public static String convertToPem(X509Certificate[] certChain) throws CertificateEncodingException {
        if (certChain == null || certChain.length == 0) {
            return "";
        }

        StringBuilder pemBuilder = new StringBuilder();
        // Base64 encoder configured to insert a line break every 64 characters
        Base64.Encoder encoder = Base64.getMimeEncoder(64, new byte[]{'\n'});

        for (X509Certificate cert : certChain) {
            pemBuilder.append("-----BEGIN CERTIFICATE-----\n");

            // Get the raw DER-encoded bytes of the certificate
            byte[] derEncoded = cert.getEncoded();
            String base64Encoded = encoder.encodeToString(derEncoded);

            pemBuilder.append(base64Encoded);

            // Ensure the block ends cleanly with a newline before the footer
            if (!base64Encoded.endsWith("\n")) {
                pemBuilder.append("\n");
            }
            pemBuilder.append("-----END CERTIFICATE-----\n");
        }

        return pemBuilder.toString();
    }
    
    // Author: AndreasSterbenz: InstallCertJFrame.java
    // Created on 22 September 2008, 13:21
    // Edit: Christophe ICARD
    public static void loadKeyStore() {
        try {
            AppLogger.info("Loading KeyStore ...");
            // Check if we have a local KeyStore
            //File _fKeyStore = new File(KEY_STORE_FILE);
            //if (!_fKeyStore.isFile()) {
            //    AppLogger.info("Keystore {0} not found", _fKeyStore);
                File dir = new File(new File(System.getProperty("java.home"), "lib"), "security");
                //_fKeyStore = new File(dir, "jssecacerts");
                File _fKeyStore = new File(dir, "jssecacerts");
                if (!_fKeyStore.isFile()) {
                    AppLogger.info("Keystore {0} not found", _fKeyStore);
                    _fKeyStore = new File(dir, "cacerts");
                    if (!_fKeyStore.isFile()) {
                        AppLogger.info("Keystore {0} not found", _fKeyStore);
                    }
                }
            //}
            if (_fKeyStore.isFile()) {
                AppLogger.info("Keystore {0} found", _fKeyStore);
            }
            InputStream inKeyStore;
            inKeyStore = new FileInputStream(_fKeyStore);
            ksKeyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            ksKeyStore.load(inKeyStore, KEY_STORE_PASS.toCharArray());
            inKeyStore.close();

            TrustManagerFactory tmfTrustManagerFactory;
            tmfTrustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmfTrustManagerFactory.init(ksKeyStore);
            tmTrustManager = (X509TrustManager) tmfTrustManagerFactory.getTrustManagers()[0];
            stmSavingTrustManager = new SavingTrustManager(tmTrustManager);
            
            AppLogger.info("KeyStore {0} Loaded.", _fKeyStore);

        } catch (FileNotFoundException ex) {
            AppLogger.severe(ex.toString(), ex);
        } catch (KeyStoreException | NoSuchAlgorithmException | CertificateException | IOException ex) {
            AppLogger.severe(ex.toString(), ex);
        }
    }

    private static String autoWrap(String sInput) {
        int _iWrap = sInput.length() / 50;
        char[] caInput = sInput.toCharArray();
        StringBuilder _sbHexByte = new StringBuilder(caInput.length + ((_iWrap + 1) * 4));
        int _iIndex = 0;
        int _iChar = 0;
        for (_iIndex = 0; _iIndex < caInput.length; _iIndex++) {
            if (_iChar > 50) {
                if (caInput[_iIndex] == ' ') {
                    _iChar = 0;
                    _sbHexByte.append("<br>");
                } else {
                    _sbHexByte.append(caInput[_iIndex]);
                }
            } else {
                _sbHexByte.append(caInput[_iIndex]);
            }
            _iChar++;
        }
        return _sbHexByte.toString();
    }

    public static String formatSAN(X509Certificate cert) throws CertificateParsingException {

        Collection<List<?>> sanList = cert.getSubjectAlternativeNames();

        if (sanList == null || sanList.isEmpty()) {
            return "No Subject Alternative Names";
        }

        StringBuilder result = new StringBuilder();

        for (List<?> san : sanList) {

            if (san.size() < 2) {
                continue;
            }

            int type = (Integer) san.get(0);
            Object value = san.get(1);

            String typeName;

            switch (type) {
                case 1:
                    typeName = "Email";
                    break;
                case 2:
                    typeName = "DNS Name";
                    break;
                case 4:
                    typeName = "Directory Name";
                    break;
                case 6:
                    typeName = "URI";
                    break;
                case 7:
                    typeName = "IP Address";
                    break;
                case 8:
                    typeName = "Registered ID";
                    break;
                default:
                    typeName = "Other (" + type + ")";
            }

            if (result.length() > 0) {
                result.append("<br>");
            }

            result.append(typeName)
                .append(": ")
                .append(value);
        }
        return result.toString();
    }

    public static boolean verifyCertificateIP(
            X509Certificate cert,
            String requestedIP) {

        if (cert == null || requestedIP == null ||
                requestedIP.trim().isEmpty()) {
            return false;
        }

        try {
            // Resolve the requested IP
            byte[] requestedAddress =
                    InetAddress.getByName(requestedIP)
                            .getAddress();

            // Get certificate SAN entries
            Collection<List<?>> sanList =
                    cert.getSubjectAlternativeNames();

            if (sanList == null || sanList.isEmpty()) {
                return false;
            }

            for (List<?> san : sanList) {

                if (san.size() < 2) {
                    continue;
                }

                int type = (Integer) san.get(0);

                // Type 7 = IP Address
                if (type == 7) {

                    String certificateIP =
                            (String) san.get(1);

                    byte[] certificateAddress =
                            InetAddress.getByName(certificateIP)
                                    .getAddress();

                    if (Arrays.equals(
                            requestedAddress,
                            certificateAddress)) {

                        return true;
                    }
                }
            }
        } catch (CertificateParsingException |
                UnknownHostException |
                ClassCastException ex) {
            AppLogger.warning("Certificate IP verification failed: {0}",ex.toString());
        }
        return false;
    }

    public static boolean isSelfSigned(X509Certificate cert) {

        if (!cert.getSubjectX500Principal()
                .equals(cert.getIssuerX500Principal())) {
            return false;
        }

        try {
            cert.verify(cert.getPublicKey());
            return true;

        } catch (Exception ex) {
            return false;
        }
    }

    private static String sshSignaturetoString(byte[] bInput) {
        StringBuilder _sbHexByte = new StringBuilder(bInput.length * 3);
        int _iIndex = 0;
        int _iByte = 0;
        int _iChar = 0;
        int _iLine = 0;
        _sbHexByte.append("0000: ");
        for (_iIndex = 0; _iIndex < bInput.length; _iIndex++) {
            if (_iChar == 8) {
                _sbHexByte.append("  ");
            } else if (_iChar == 16) {
                _sbHexByte.append("<br>00");
                _sbHexByte.append(_iLine);
                _sbHexByte.append("0: ");
                _iChar = 0;
                _iLine++;
            }
            _iByte = (int) bInput[_iIndex] & 0xFF;
            _sbHexByte.append(HEXDIGITS[_iByte >> 4]);
            _sbHexByte.append(HEXDIGITS[_iByte & 15]);
            _sbHexByte.append(' ');
            _iChar++;
        }
        return _sbHexByte.toString();
    }
    
    public static void addPemToCacerts(String pemFilePath, String alias) throws Exception {
        // 1. Locate the default cacerts file and define the default password
        String javaHome = System.getProperty("java.home");
        //String cacertsPath = Paths.get(javaHome, "lib", "security", "cacerts").toString();
        // Define paths based on Java version architecture
        File cacertsFile;
        // Java 9 and above stores it directly in lib/security
        cacertsFile = new File(javaHome, "lib" + File.separator + "security" + File.separator + "cacerts");
        // Fallback for Java 8 and older versions which stored it under jre/lib/security
        if (!cacertsFile.exists()) {
            cacertsFile = new File(javaHome, "jre" + File.separator + "lib" + File.separator + "security" + File.separator + "cacerts");
        }
        String cacertsPath = cacertsFile.getAbsolutePath();
        char[] cacertsPass = KEY_STORE_PASS.toCharArray(); // Standard default Java password
        
        // 2. Load the existing cacerts KeyStore
        KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        try (FileInputStream fis = new FileInputStream(cacertsPath)) {
            keyStore.load(fis, cacertsPass);
        }

        // 3. Parse the PEM certificate file
        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
        Certificate certificate;
        try (FileInputStream fis = new FileInputStream(pemFilePath)) {
            certificate = certFactory.generateCertificate(fis);
        }

        // 4. Check if the certificate already exist
        if (keyStore.containsAlias(alias)) {
            if (keyStore.isKeyEntry(alias)) {
                AppLogger.info("Alias ''{0}'' is a private key entry. Refusing to replace.",alias);
                return;
            }
            Certificate existingCert = keyStore.getCertificate(alias);
            if (existingCert != null && existingCert.equals(certificate)) {
                AppLogger.info("Certificate ''{0}'' already exists and is identical",alias);
                return;
            } else {
                AppLogger.warning("Certificate ''{0}'' already exists but is different. Replacing it.",alias);
            }
        }

        // 5. Add the certificate to the KeyStore
        keyStore.setCertificateEntry(alias, certificate);

        // 6. Write the modified KeyStore back to the cacerts file
        try (FileOutputStream fos = new FileOutputStream(cacertsPath)) {
            keyStore.store(fos, cacertsPass);
        }
        
        System.out.println("Certificate successfully added with alias: " + alias);
    }
    
    public static int checkHTTPs(String sIP) {
        
        int _iHTTPs = -1;
        String _sURL;
        String _sMethod = "HEAD";
        int _iResponceCode;
        
        _sURL = "http://" + sIP;
        
        System.setProperty("http.keepAlive", "false");
        
        boolean _xExitLoop = false;
        while (_xExitLoop == false) {
            URL _URL;
            URLConnection _URLcon;
            try {
                //_URL = new URL(_sURL);
                _URL = new URI(_sURL).toURL();
                // open a connection to the given url
                _URLcon = _URL.openConnection();
                // set the connection timeout to 5 seconds (default 15s)
                _URLcon.setConnectTimeout(5000);
                // set the read timeout to 10 seconds (default 60s)
                _URLcon.setReadTimeout(10000);

                // JMD - this is a better way to do it that doesn't override the default SSL factory.
                if (_URLcon instanceof HttpsURLConnection) {

                    loadKeyStore();

                    try {
                        HttpsURLConnection _HTTPscon = (HttpsURLConnection) _URLcon;
                        // Disable the automatir redirection system we just need to check if the port is Open or not
                        _HTTPscon.setInstanceFollowRedirects(false);
                        HttpsURLConnection.setFollowRedirects(false);
                        // Get a new SSL context
                        //SSLContext sslcContext = SSLContext.getInstance("TLSv1.2");
                        SSLContext sslcContext = SSLContext.getInstance("TLS");
                        sslcContext.init(null, new TrustManager[]{stmSavingTrustManager}, new java.security.SecureRandom());
                        // Set our connection to use this SSL context, with the "Trust all" manager in place.
                        _HTTPscon.setSSLSocketFactory(sslcContext.getSocketFactory());
                        // Set up a Hostname Verifier to trust all hosts
                        //HostnameVerifier allHostsValid = (String hostname, SSLSession session) -> true;
                        // Set the hostname verifier.
                        //_HTTPscon.setHostnameVerifier(allHostsValid);

                        // Start of the HTTP Request
                        try {
                            _HTTPscon.setRequestMethod(_sMethod);
                            try {
                                _iResponceCode = _HTTPscon.getResponseCode();
                                if (_iResponceCode == HttpsURLConnection.HTTP_NOT_FOUND) {
                                    _xExitLoop = true;
                                    _iHTTPs = -1;
                                } else {
                                    switch (_iResponceCode) {
                                        case HttpsURLConnection.HTTP_OK:
                                            _xExitLoop = true;
                                            _iHTTPs = 1;
                                            break;
                                        case HttpsURLConnection.HTTP_MOVED_PERM: // 301 Moved Permanently
                                        case HttpsURLConnection.HTTP_MOVED_TEMP: // 302 Found
                                        case 307: // 307 Temporary Redirect (since HTTP/1.1)
                                        case 308: // 308 Permanent Redirect (RFC 7538)
                                            _xExitLoop = true;
                                            _iHTTPs = 1;
                                            break;
                                            /*
                                            _sURL = _HTTPscon.getHeaderField("Location");
                                            if (!(_sURL.toLowerCase().contains(sIP.toLowerCase()))) {
                                                // The redirection is a HTTPs URL.
                                                _sURL = sIP + _sURL;
                                            }
                                            if (!(_sURL.toLowerCase().contains("https"))) {
                                                // The redirection is a HTTPs URL.
                                                _sURL = "https://" + _sURL;
                                            }
                                            break;
                                            */
                                        case HttpsURLConnection.HTTP_BAD_METHOD:
                                            _sMethod = "GET";
                                            break;
                                        default:
                                            AppLogger.warning("HTTPs return code: {0}", Integer.toString(_iResponceCode));
                                            _xExitLoop = true;
                                            _iHTTPs = -1;
                                            break;
                                    }
                                }
                            } catch (SSLException exSSL) {
                                // Get the certificate
                                //X509Certificate[] _Cert = stmSavingTrustManager.getAcceptedIssuers();
                                X509Certificate[] _Cert = stmSavingTrustManager.getServerChain();
                                // Check that a certificate was received
                                if (_Cert == null || _Cert.length == 0) {
                                    AppLogger.warning("HTTPS handshake failed without a captured certificate: {0}", exSSL.toString());
                                    _xExitLoop = true;
                                    _iHTTPs = -2;

                                } else {
                                    // 1. Check certificate validity dates
                                    try {
                                        _Cert[0].checkValidity();
                                        AppLogger.info("Certificate dates verified");
                                        // 2. Check self-signature
                                        try {
                                            boolean _xSelfSigned = isSelfSigned(_Cert[0]);
                                            if (_xSelfSigned) {
                                                _Cert[0].verify(_Cert[0].getPublicKey());
                                                AppLogger.info("Certificate self-signature verified");
                                            }
                                            if (!verifyCertificateIP(_Cert[0], sIP)) {
                                                AppLogger.warning("Certificate SAN does not match requested IP: {0}",sIP);
                                                _xExitLoop = true;
                                                _iHTTPs = -2;
                                            } else {
                                                AppLogger.info("Certificate SAN matches requested IP: {0}",sIP);
                                                // Create the parser
                                                MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
                                                MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
                                                MessageDigest md5 = MessageDigest.getInstance("MD5");
                                                // Parse the first cert
                                                byte[] _Encoded = _Cert[0].getEncoded();
                                                sha256.update(_Encoded);
                                                sha1.update(_Encoded);
                                                md5.update(_Encoded);
                                                // Turn off metal's use of bold fonts
                                                UIManager.put("swing.boldMetal", Boolean.FALSE);
                                                // New JFrame for the Dialog
                                                JFrame frame = new JFrame();

                                                String sHTMLMessage = ""
                                                        + "<html>"
                                                        + "	<head>"
                                                        + "		<style>"
                                                        + "			BODY {FONT-FAMILY: Segoe UI, Helvetica, Arial, sans-serif; FONT-SIZE: 13pt;}"
                                                        + "			.Left{FONT-SIZE: 11pt; BACKGROUND-COLOR: #FFFFFF; COLOR: #000000; BORDER-LEFT: #000000 1px solid; BORDER-TOP: #000000 1px solid; BORDER-RIGHT: #000000 0px solid; BORDER-BOTTOM: #000000 0px solid;}"
                                                        + "			.Right{FONT-SIZE: 11pt; BACKGROUND-COLOR: #FFFFFF; COLOR: #000000; BORDER-LEFT: #000000 1px solid; BORDER-TOP: #000000 1px solid; BORDER-RIGHT: #000000 1px solid; BORDER-BOTTOM: #000000 0px solid;}"
                                                        + "			.LastLeft{FONT-SIZE: 11pt; BACKGROUND-COLOR: #FFFFFF; COLOR: #000000; BORDER-LEFT: #000000 1px solid; BORDER-TOP: #000000 1px solid; BORDER-RIGHT: #000000 0px solid; BORDER-BOTTOM: #000000 1px solid;}"
                                                        + "			.LastRight{FONT-SIZE: 11pt; BACKGROUND-COLOR: #FFFFFF; COLOR: #000000; BORDER-LEFT: #000000 1px solid; BORDER-TOP: #000000 1px solid; BORDER-RIGHT: #000000 1px solid; BORDER-BOTTOM: #000000 1px solid;}"
                                                        + "			.Valid{BACKGROUND-COLOR: #FFFFFF; COLOR: #000000; BORDER-BOTTOM: #FFFFFF 1px solid; BORDER-LEFT: #FFFFFF 1px solid; BORDER-RIGHT: #FFFFFF 1px solid; BORDER-TOP: #FFFFFF 1px solid;}"
                                                        + "		</style>"
                                                        + "	</head>"
                                                        + "	<body>"
                                                        + "		<font size=\"6\"><b>Do you want to Continue?</b></font><br>"
                                                        + "		<font color=\"red\">The connection to the following website is untrusted.</font><br>"
                                                        + "		URL:&nbsp;&nbsp;" + _sURL + "<br>"
                                                        + "		Certificate Detail:<br>"
                                                        + "		<table border=\"0\" cellpadding=\"2\" cellspacing=\"0\">"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "Version:" + " </td>"
                                                        + "				<td class=\"Right\"> " + _Cert[0].getVersion() + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "Serial Number:" + " </td>"
                                                        + "				<td class=\"Right\"> " + autoWrap(_Cert[0].getSerialNumber().toString()) + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "Signature Algorithm:" + " </td>"
                                                        + "				<td class=\"Right\"> " + autoWrap(_Cert[0].getSigAlgName()) + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "Issuer:" + " </td>"
                                                        + "				<td class=\"Right\"> " + autoWrap(_Cert[0].getIssuerX500Principal().toString()) + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\">" + "Validity:" + "</td>"
                                                        + "				<td class=\"Right\">"
                                                        + "					<table border=\"0\" cellpadding=\"0\" cellspacing=\"0\">"
                                                        + "						<tr>"
                                                        + "							<td class=\"Valid\"> " + "From:" + " </td>"
                                                        + "							<td class=\"Valid\"> " + _Cert[0].getNotBefore().toString() + " </td>"
                                                        + "						</tr>"
                                                        + "						<tr>"
                                                        + "							<td class=\"Valid\"> " + "To:" + "</td>"
                                                        + "							<td class=\"Valid\"> " + _Cert[0].getNotAfter().toString() + " </td>"
                                                        + "						</tr>"
                                                        + "					</table>"
                                                        + "				</td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "Subject:" + " </td>"
                                                        + "				<td class=\"Right\"> " + autoWrap(_Cert[0].getSubjectX500Principal().toString()) + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "SAN:" + " </td>"
                                                        + "				<td class=\"Right\"> " + formatSAN(_Cert[0]) + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "Signature:" + " </td>"
                                                        + "				<td class=\"Right\"> " + sshSignaturetoString(_Cert[0].getSignature()) + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "MD5 Fingerprint:" + " </td>"
                                                        + "				<td class=\"Right\"> " + autoWrap(toHexString(md5.digest())) + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"Left\"> " + "SHA 1 Fingerprint:" + " </td>"
                                                        + "				<td class=\"Right\"> " + autoWrap(toHexString(sha1.digest())) + " </td>"
                                                        + "			</tr>"
                                                        + "			<tr>"
                                                        + "				<td valign=\"top\" class=\"LastLeft\"> " + "SHA 256 Fingerprint:" + " </td>"
                                                        + "				<td class=\"LastRight\"> " + autoWrap(toHexString(sha256.digest())) + " </td>"
                                                        + "			</tr>"
                                                        + "		</table>"
                                                        + "	</body>"
                                                        + "</html>";
                                                int _iDialogOption = 0;
                                                _iDialogOption = JOptionPane.showConfirmDialog(frame, sHTMLMessage,
                                                        "Security Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null);
                                                if (_iDialogOption == JOptionPane.YES_OPTION) {
                                                    // Convert the cert to a Pem file ready string
                                                    String _PemCert = convertToPem(_Cert);
                                                    try (FileOutputStream out = new FileOutputStream(CA_FILE)) {
                                                        out.write(_PemCert.getBytes());

                                                        AppLogger.info("Certificate : {0}", _PemCert);
                                                        
                                                        String certAlias = NetworkAddress.addressResolver(sIP);
                                                        AppLogger.info("certAlias: {0}", certAlias);
                                                        /*
                                                        // Add to certificate to default cacert store
                                                        try {
                                                            addPemToCacerts(CA_FILE, certAlias);
                                                        } catch (Exception ex1) {
                                                            AppLogger.severe(ex1.toString(), ex1);
                                                            _xExitLoop = true;
                                                            _iHTTPs = -1;
                                                        }
                                                        */
                                                        try {

                                                            int result  = AdminLauncher.installCertificate(
                                                                    CA_FILE,
                                                                    certAlias
                                                            );

                                                            switch (result) {

                                                                case AdminLauncher.EXIT_SUCCESS:
                                                                    AppLogger.info("Certificate installation completed");
                                                                    break;

                                                                default:
                                                                    AppLogger.severe("Certificate installation failed");
                                                                    _xExitLoop = true;
                                                                    _iHTTPs = -2;
                                                            }

                                                        } catch (Exception exInstall) {
                                                            AppLogger.warning("Cannot install certificate: {0}", exInstall.toString());
                                                            //LOGGER.log(Level.SEVERE, "Cannot install certificate", e);
                                                            _xExitLoop = true;
                                                            _iHTTPs = -2;
                                                        }

                                                        //AppLogger.info("Certificate : {0}", _Cert[0]);
                                                        // Add to certificate to local TrustStore
                                                        //importCertificates(sIP, _Cert[0]);
                                                    } catch (Exception exStream) {
                                                        AppLogger.warning("Cannot install certificate: {0}", exStream.toString());
                                                        //LOGGER.log(Level.SEVERE, "Cannot install certificate", e);
                                                        _xExitLoop = true;
                                                        _iHTTPs = -2;
                                                    }
                                                } else {
                                                    AppLogger.info("Certificate invalid: {0}", exSSL.toString());
                                                    _xExitLoop = true;
                                                    _iHTTPs = -3;
                                                }
                                                frame.dispose();
                                            }
                                        } catch (Exception exCertSign) {
                                            AppLogger.warning("Certificate self-signature verification failed: {0}", exCertSign.toString());
                                            _xExitLoop = true;
                                            _iHTTPs = -2;
                                        }
                                    } catch (Exception exCertDate) {
                                        AppLogger.warning("Certificate dates verification failed: {0}", exCertDate.toString());
                                        _xExitLoop = true;
                                        _iHTTPs = -2;
                                    }
                                }
                            }
                        } catch (IOException ex) {
                            AppLogger.fine("HTTPs Failed: {0}", ex.toString());
                            _xExitLoop = true;
                            _iHTTPs = -1;
                        } finally {
                            _HTTPscon.disconnect();
                        }
                        // End of the HTTP Request

                    } catch (NoSuchAlgorithmException | KeyManagementException ex) {
                        AppLogger.severe(ex.toString(), ex);
                        _xExitLoop = true;
                        _iHTTPs = -1;
                    }
                } else if (_URLcon instanceof HttpURLConnection) {
                    HttpURLConnection _HTTPcon = (HttpURLConnection) _URLcon;
                    // Disable the automatir redirection system we just need to check if the port is Open or not
                    _HTTPcon.setInstanceFollowRedirects(false);
                    HttpURLConnection.setFollowRedirects(false);
                    // Start of the HTTP Request
                    try {
                        _HTTPcon.setRequestMethod(_sMethod);
                        _iResponceCode = _HTTPcon.getResponseCode();
                        if (_iResponceCode == HttpURLConnection.HTTP_NOT_FOUND) {
                            _xExitLoop = true;
                            _iHTTPs = -1;
                        } else {
                            switch (_iResponceCode) {
                                case HttpURLConnection.HTTP_OK:
                                    _xExitLoop = true;
                                    _iHTTPs = 0;
                                    break;
                                case HttpURLConnection.HTTP_MOVED_PERM: // 301 Moved Permanently
                                case HttpURLConnection.HTTP_MOVED_TEMP: // 302 Found
                                case 307: // 307 Temporary Redirect (since HTTP/1.1)
                                case 308: // 308 Permanent Redirect (RFC 7538)
                                    if (_HTTPcon.getHeaderField("Location").toLowerCase().contains("https")) {
                                        // The redirection is a HTTPs URL.
                                        _sURL = _HTTPcon.getHeaderField("Location");
                                        AppLogger.fine("HTTP Redirected to HTTPs: {0}", _sURL);
                                    } else {
                                        _xExitLoop = true;
                                        _iHTTPs = 0;
                                    }
                                    break;
                                case HttpURLConnection.HTTP_BAD_METHOD:
                                    _sMethod = "GET";
                                    break;
                                default:
                                    AppLogger.warning("HTTP return code: {0}", Integer.toString(_iResponceCode));
                                    _xExitLoop = true;
                                    _iHTTPs = -1;
                                    break;
                            }
                        }
                    } catch (IOException ex) {
                        // error occurred connecting to the server.
                        _sURL = "https://" + sIP;
                        AppLogger.fine("HTTP Failed try HTTPs: {0}", ex.toString());
                    } finally {
                        _HTTPcon.disconnect();
                    }
                    // End of the HTTP Request
                }
            } catch (URISyntaxException | IllegalArgumentException | MalformedURLException ex) {
                // unknown protocol is specified.
                AppLogger.severe(ex.toString(), ex);
                _xExitLoop = true;
                _iHTTPs = -1;
            } catch (IOException ex) {
                // I/O exception occurs
                AppLogger.severe(ex.toString(), ex);
                _xExitLoop = true;
                _iHTTPs = -1;
            }
        }
        return _iHTTPs;
    }

    public static int downloadWebVisu(boolean xHttps, String sIP, String sPage) {

        int _iWebvisu = 0;
        String _sURL;
        int _iResponceCode = 0;

        if (xHttps) {
            _sURL = "https://" + sIP;
        } else {
            _sURL = "http://" + sIP;
        }

        URL _URL;
        URLConnection _URLcon;

        System.setProperty("http.keepAlive", "false");

        String _sTestURL;

        boolean _xExitLoop = false;
        while (_xExitLoop == false) {

            _iWebvisu += 1;
            switch (_iWebvisu) {
                case 1: // the webvisu is direct (port 80, path "")
                    _sTestURL = _sURL + "/" + sPage;
                    break;
                case 2: // the webvisu is for a 750-88x (port 80, path "/plc/")
                    _sTestURL = _sURL + "/plc/" + sPage;
                    break;
                case 3: // the webvisu is for an PFC (port 80, path "/webvisu/")
                    _sTestURL = _sURL + "/webvisu/" + sPage;
                    break;
                case 4: // the webvisu is for an pfc (port 8080, path "")
                    _sTestURL = _sURL + ":8080";
                    break;
                case 5: // the webvisu is for an IPC (port 8080, path "")
                    _sTestURL = _sURL + ":8080/" + sPage;
                    break;
                default:
                    return (0);
            }

            try {
                //_URL = new URL(_sTestURL);
                _URL = new URI(_sTestURL).toURL();
                // open a connection to the given url
                _URLcon = _URL.openConnection();
                // set the connection timeout to 5 seconds (default 15s)
                _URLcon.setConnectTimeout(5000);
                // set the read timeout to 10 seconds (default 60s)
                _URLcon.setReadTimeout(10000);
                // JMD - this is a better way to do it that doesn't override the default SSL factory.
                if (_URLcon instanceof HttpsURLConnection) {

                    if (ksKeyStore == null) {
                        loadKeyStore();
                    }

                    try {

                        HttpsURLConnection _HTTPscon = (HttpsURLConnection) _URLcon;
                        // Get a new SSL context
                        //SSLContext sslcContext = SSLContext.getInstance("TLSv1.2");
                        SSLContext sslcContext = SSLContext.getInstance("TLS");
                        sslcContext.init(null, new TrustManager[]{stmSavingTrustManager}, new java.security.SecureRandom());
                        // Set our connection to use this SSL context, with the "Trust all" manager in place.
                        _HTTPscon.setSSLSocketFactory(sslcContext.getSocketFactory());
                        // Set up a Hostname Verifier to trust all hosts
                        //HostnameVerifier allHostsValid = (String hostname, SSLSession session) -> true;
                        // Set the hostname verifier.
                        //_HTTPscon.setHostnameVerifier(allHostsValid);

                        // Start of the HTTP Request
                        try {
                            try {
                                _iResponceCode = _HTTPscon.getResponseCode();
                                switch (_iResponceCode) {
                                    case HttpURLConnection.HTTP_OK:
                                        InputStream in = _HTTPscon.getInputStream();
                                        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                                        StringBuilder _sbWebVisuHtm = new StringBuilder(500000);
                                        String line;
                                        line = reader.readLine();
                                        while (line != null) {
                                            _sbWebVisuHtm.append(line);
                                            line = reader.readLine();
                                        }
                                        String _sWebVisuHtm = _sbWebVisuHtm.toString();

                                        if (_sWebVisuHtm.contains("<APPLET")) {
                                            // CoDeSys 2.3 WebVisu

                                            String _sFileName = sPage;
                                            FileWriter _fileWriter = null;

                                            try {
                                                // true to append / false to overwrite.
                                                _fileWriter = new FileWriter(_sFileName, false);
                                                _fileWriter.append(_sWebVisuHtm);

                                                AppLogger.fine("{0} file was created successfully !!!", sPage);

                                            } catch (FileNotFoundException ex) {
                                                AppLogger.severe(ex.toString(), ex);
                                            } catch (IOException ex) {
                                                AppLogger.severe(ex.toString(), ex);
                                            } finally {
                                                if (_fileWriter != null) {
                                                    try {
                                                        _fileWriter.flush();
                                                    } catch (IOException ex) {
                                                        AppLogger.severe(ex.toString(), ex);
                                                    }
                                                    try {
                                                        _fileWriter.close();
                                                    } catch (IOException ex) {
                                                        AppLogger.severe(ex.toString(), ex);
                                                    }
                                                }
                                            }
                                        } else if (_sWebVisuHtm.contains("There is currently no WebVisu stored in this controller.")){
                                            // No CoDeSys WebVisu
                                            _iWebvisu = 0;
                                        } else if (_sWebVisuHtm.contains("Webvisu not supported")){
                                            // CoDeSys 3.x WebVisu
                                            RunHtmlWebVisu.runWebVisuURI(_sTestURL);
                                            _iWebvisu = -1;
                                        } else {
                                            // Unknown
                                            _iWebvisu = 0;
                                        }
                                        try {
                                            if (in != null) {
                                                in.close();
                                            }
                                        } catch (IOException ex) {
                                            AppLogger.severe(ex.toString(), ex);
                                        }
                                        _xExitLoop = true;
                                        _HTTPscon.disconnect();
                                        break;
                                    case HttpURLConnection.HTTP_MOVED_TEMP:
                                        _sURL = _HTTPscon.getHeaderField("Location");
                                        _iWebvisu -= 1;
                                        break;
                                    //default :
                                    //    _iWebvisu = 0;
                                    //    break;
                                }
                            } catch (SSLException ex) {
                                AppLogger.severe(ex.toString(), ex);
                            }
                        } catch (IOException ex) {
                            AppLogger.fine("URL {0} don''t exist: {1}", new Object[]{_sURL, ex.toString()});
                        }
                        // End of the HTTP Request
                    } catch (NoSuchAlgorithmException | KeyManagementException ex) {
                        AppLogger.severe(ex.toString(), ex);
                    }
                } else if (_URLcon instanceof HttpURLConnection) {
                    HttpURLConnection _HTTPcon = (HttpURLConnection) _URLcon;
                    // Start of the HTTP Request
                    try {
                        _iResponceCode = _HTTPcon.getResponseCode();
                        switch (_iResponceCode) {
                            case HttpURLConnection.HTTP_OK:
                                InputStream in = _HTTPcon.getInputStream();
                                BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                                StringBuilder _sbWebVisuHtm = new StringBuilder(500000);
                                String line;
                                line = reader.readLine();
                                while (line != null) {
                                    _sbWebVisuHtm.append(line);
                                    line = reader.readLine();
                                }
                                String _sWebVisuHtm = _sbWebVisuHtm.toString();

                                if (_sWebVisuHtm.contains("<APPLET")) {

                                    String _sFileName = sPage;
                                    FileWriter _fileWriter = null;

                                    try {
                                        // true to append / false to overwrite.
                                        _fileWriter = new FileWriter(_sFileName, false);
                                        _fileWriter.append(_sWebVisuHtm);

                                        AppLogger.fine("{0} file was created successfully !!!", sPage);

                                    } catch (FileNotFoundException ex) {
                                        AppLogger.severe(ex.toString(), ex);
                                    } catch (IOException ex) {
                                        AppLogger.severe(ex.toString(), ex);
                                    } finally {
                                        if (_fileWriter != null) {
                                            try {
                                                _fileWriter.flush();
                                            } catch (IOException ex) {
                                                AppLogger.severe(ex.toString(), ex);
                                            }
                                            try {
                                                _fileWriter.close();
                                            } catch (IOException ex) {
                                                AppLogger.severe(ex.toString(), ex);
                                            }
                                        }
                                    }
                                } else if (_sWebVisuHtm.contains("There is currently no WebVisu stored in this controller.")){
                                    // No CoDeSys WebVisu
                                    _iWebvisu = 0;
                                } else if (_sWebVisuHtm.contains("Webvisu not supported")){
                                    // CoDeSys 3.x WebVisu
                                    RunHtmlWebVisu.runWebVisuURI(_sTestURL);
                                    _iWebvisu = -1;
                                } else {
                                    // Unknown
                                    _iWebvisu = 0;
                                }
                                try {
                                    if (in != null) {
                                        in.close();
                                    }
                                } catch (IOException ex) {
                                    AppLogger.severe(ex.toString(), ex);
                                }
                                _xExitLoop = true;
                                _HTTPcon.disconnect();
                                break;
                            case HttpURLConnection.HTTP_MOVED_TEMP:
                                _sURL = _HTTPcon.getHeaderField("Location");
                                _iWebvisu -= 1;
                                break;
                            //default :
                            //    _iWebvisu = 0;
                            //    break;
                        }
                    } catch (IOException ex) {
                        AppLogger.fine("URL {0} don''t exist: {1}", new Object[]{_sURL, ex.toString()});
                    }
                    // End of the HTTP Request
                }
            } catch (URISyntaxException | IllegalArgumentException | MalformedURLException ex) {
                // unknown protocol is specified.
                AppLogger.severe(ex.toString(), ex);
            } catch (IOException ex) {
                // I/O exception occurs
                AppLogger.severe(ex.toString(), ex);
            }
        }
        return _iWebvisu;
    }

    public static boolean downloadURL(boolean xHttps, String sIP, String sPath, String sFilename) {

        boolean _xDownload = false;
        String _sURL;
        int _iResponceCode = 0;

        if (xHttps) {
            _sURL = "https://" + sIP + sPath + sFilename;
        } else {
            _sURL = "http://" + sIP + sPath + sFilename;
        }

        URL _URL;
        URLConnection _URLcon;

        System.setProperty("http.keepAlive", "false");

        boolean _xExitLoop = false;
        while (_xExitLoop == false) {

            try {
                //_URL = new URL(_sURL);
                _URL = new URI(_sURL).toURL();
                // open a connection to the given url
                _URLcon = _URL.openConnection();
                // set the connection timeout to 5 seconds (default 15s)
                _URLcon.setConnectTimeout(5000);
                // set the read timeout to 10 seconds (default 60s)
                _URLcon.setReadTimeout(10000);
                // JMD - this is a better way to do it that doesn't override the default SSL factory.
                if (_URLcon instanceof HttpsURLConnection) {

                    if (ksKeyStore == null) {
                        loadKeyStore();
                    }
                    try {

                        HttpsURLConnection _HTTPscon = (HttpsURLConnection) _URLcon;
                        // Get a new SSL context
                        //SSLContext sslcContext = SSLContext.getInstance("TLSv1.2");
                        SSLContext sslcContext = SSLContext.getInstance("TLS");
                        sslcContext.init(null, new TrustManager[]{stmSavingTrustManager}, new java.security.SecureRandom());
                        // Set our connection to use this SSL context, with the "Trust all" manager in place.
                        _HTTPscon.setSSLSocketFactory(sslcContext.getSocketFactory());
                        // Set up a Hostname Verifier to trust all hosts
                        //HostnameVerifier allHostsValid = (String hostname, SSLSession session) -> true;
                        // Set the hostname verifier.
                        //_HTTPscon.setHostnameVerifier(allHostsValid);

                        // Start of the HTTP Request
                        try {
                            try {
                                _iResponceCode = _HTTPscon.getResponseCode();
                                if (_iResponceCode == HttpURLConnection.HTTP_NOT_FOUND) {
                                    _xExitLoop = true;
                                    _xDownload = false;
                                } else {
                                    switch (_iResponceCode) {
                                        case HttpURLConnection.HTTP_OK:
                                            //int _FileSize = _HTTPscon.getContentLength();
                                            //get connection inputstream
                                            InputStream in = _HTTPscon.getInputStream();
                                            FileOutputStream _fos = null;
                                            try {
                                                //open outputstream to local file
                                                _fos = new FileOutputStream(sFilename);
                                                //declare 4KB buffer
                                                byte[] _buffer = new byte[4096];
                                                int _iBytesRead = 0;
                                                _iBytesRead = in.read(_buffer);
                                                //while we have availble data, continue downloading and storing to local file
                                                while (_iBytesRead > 0) {
                                                    _fos.write(_buffer, 0, _iBytesRead);
                                                    _iBytesRead = in.read(_buffer);
                                                }
                                            } catch (FileNotFoundException ex) {
                                                AppLogger.severe(ex.toString(), ex);
                                            } finally {
                                                try {
                                                    if (in != null) {
                                                        in.close();
                                                    }
                                                } catch (IOException ex) {
                                                    AppLogger.severe(ex.toString(), ex);
                                                }
                                                if (_fos != null) {
                                                    _fos.close();
                                                }
                                            }
                                            _xExitLoop = true;
                                            _xDownload = true;
                                            break;
                                        case HttpURLConnection.HTTP_MOVED_PERM: // 301 Moved Permanently
                                        case HttpURLConnection.HTTP_MOVED_TEMP: // 302 Found
                                        case 307: // 307 Temporary Redirect (since HTTP/1.1)
                                        case 308: // 308 Permanent Redirect (RFC 7538)
                                            _sURL = _HTTPscon.getHeaderField("Location");
                                            break;
                                        default:
                                            AppLogger.warning("HTTP return code: {0}", Integer.toString(_iResponceCode));
                                            _xExitLoop = true;
                                            break;
                                    }
                                }
                            } catch (SSLException ex) {
                                AppLogger.severe(ex.toString(), ex);
                                _xExitLoop = true;
                                _xDownload = false;
                            }
                        } catch (IOException ex) {
                            AppLogger.fine("URL {0} don''t exist: {1}", new Object[]{_sURL, ex.toString()});
                            _xExitLoop = true;
                            _xDownload = false;
                        } finally {
                            _HTTPscon.disconnect();
                        }
                        // End of the HTTP Request
                    } catch (NoSuchAlgorithmException | KeyManagementException ex) {
                        AppLogger.severe(ex.toString(), ex);
                        _xExitLoop = true;
                        _xDownload = false;
                    }
                } else if (_URLcon instanceof HttpURLConnection) {
                    HttpURLConnection _HTTPcon = (HttpURLConnection) _URLcon;
                    // Start of the HTTP Request
                    try {
                        _iResponceCode = _HTTPcon.getResponseCode();
                        if (_iResponceCode == HttpURLConnection.HTTP_NOT_FOUND) {
                            _xExitLoop = true;
                            _xDownload = false;
                        } else {
                            switch (_iResponceCode) {
                                case HttpURLConnection.HTTP_OK:
                                    //int _FileSize = _HTTPcon.getContentLength();
                                    //get connection inputstream
                                    InputStream in = _HTTPcon.getInputStream();
                                    FileOutputStream _fos = null;
                                    try {
                                        //open outputstream to local file
                                        _fos = new FileOutputStream(sFilename);
                                        //declare 4KB buffer
                                        byte[] _buffer = new byte[4096];
                                        int _iBytesRead = 0;
                                        _iBytesRead = in.read(_buffer);
                                        //while we have availble data, continue downloading and storing to local file
                                        while (_iBytesRead > 0) {
                                            _fos.write(_buffer, 0, _iBytesRead);
                                            _iBytesRead = in.read(_buffer);
                                        }
                                    } catch (FileNotFoundException ex) {
                                        AppLogger.severe(ex.toString(), ex);
                                    } finally {
                                        try {
                                            if (in != null) {
                                                in.close();
                                            }
                                        } catch (IOException ex) {
                                            AppLogger.severe(ex.toString(), ex);
                                        }
                                        if (_fos != null) {
                                            _fos.close();
                                        }
                                    }
                                    _xExitLoop = true;
                                    _xDownload = true;
                                    break;
                                case HttpURLConnection.HTTP_MOVED_PERM: // 301 Moved Permanently
                                case HttpURLConnection.HTTP_MOVED_TEMP: // 302 Found
                                case 307: // 307 Temporary Redirect (since HTTP/1.1)
                                case 308: // 308 Permanent Redirect (RFC 7538)
                                    _sURL = _HTTPcon.getHeaderField("Location");
                                    break;
                                default:
                                    AppLogger.warning("HTTP return code: {0}", Integer.toString(_iResponceCode));
                                    _xExitLoop = true;
                                    break;
                            }
                        }
                    } catch (IOException ex) {
                        AppLogger.fine("URL {0} don''t exist: {1}", new Object[]{_sURL, ex.toString()});
                        _xExitLoop = true;
                        _xDownload = false;
                    } finally {
                        _HTTPcon.disconnect();
                    }
                    // End of the HTTP Request
                }
            } catch (URISyntaxException | IllegalArgumentException | MalformedURLException ex) {
                // unknown protocol is specified.
                AppLogger.severe(ex.toString(), ex);
                _xExitLoop = true;
                _xDownload = false;
            } catch (IOException ex) {
                // I/O exception occurs
                AppLogger.severe(ex.toString(), ex);
                _xExitLoop = true;
                _xDownload = false;
            }
        }
        return _xDownload;
    }

    public static void main(String[] args) {
        int _iHTTPs = 0;
        int _iWebvisuhtm = 0;
        boolean _xWebvisujar = false;
        boolean _xMinmljar = false;
        String _sIP;
        String _sPath;
        String _sWebvisuhtm = "webvisu.htm"; //needs to be replaced with local file path
        String _sWebvisujar = "webvisu.jar"; //needs to be replaced with local file path
        String _sMinmljar = "minml.jar"; //needs to be replaced with local file path

        _sIP = "10.210.12.105";
        _iHTTPs = checkHTTPs(_sIP);
        if (_iHTTPs >= 0) {
            boolean _xHTTPs = false;
            if (_iHTTPs == 1) {
                _xHTTPs = true;
            }
            AppLogger.info("Is {0} HTTPs: {1}", new Object[]{_sIP, _xHTTPs});
            _iWebvisuhtm = downloadWebVisu(_xHTTPs, _sIP, _sWebvisuhtm);
            AppLogger.info("{0} Webvisu type: {1}", new Object[]{_sIP, _iWebvisuhtm});
            if (_iWebvisuhtm != 0) {
                switch (_iWebvisuhtm) {
                    case 1: // the webvisu is direct (path "/")
                        _sPath = "/";
                        break;
                    case 2: // the webvisu is for a 750-88x (path "/plc/")
                        _sPath = "/PLC/";
                        break;
                    case 3: // the webvisu is for an PFC (path "/webvisu/")
                        _sPath = "/webvisu/";
                        break;
                    case 4: // the webvisu is for an pfc (port 8080, path "")
                        _sPath = ":8080";
                        break;
                    case 5: // the webvisu is for an IPC (port 8080, path "")
                        _sPath = ":8080/webvisu.htm";
                        break;
                    default:
                        _sPath = "/";
                        break;
                }
                AppLogger.info("{0} got a WebVisu", new Object[]{_sIP});
                AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisuhtm, _sIP});
                _xWebvisujar = downloadURL(_xHTTPs, _sIP, _sPath, _sWebvisujar);
                if (_xWebvisujar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisujar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sWebvisujar});
                }
                _xMinmljar = downloadURL(_xHTTPs, _sIP, _sPath, _sMinmljar);
                if (_xMinmljar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sMinmljar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sMinmljar});
                }
            } else {
                AppLogger.info("{0} don't have a WebVisu", new Object[]{_sIP});
            }
        }

        _sIP = "192.168.1.2";
        _iHTTPs = checkHTTPs(_sIP);
        if (_iHTTPs >= 0) {
            boolean _xHTTPs = false;
            if (_iHTTPs == 1) {
                _xHTTPs = true;
            }
            AppLogger.info("Is {0} HTTPs: {1}", new Object[]{_sIP, _xHTTPs});
            _iWebvisuhtm = downloadWebVisu(_xHTTPs, _sIP, _sWebvisuhtm);
            AppLogger.info("{0} Webvisu type: {1}", new Object[]{_sIP, _iWebvisuhtm});
            if (_iWebvisuhtm != 0) {
                switch (_iWebvisuhtm) {
                    case 1: // the webvisu is direct (path "/")
                        _sPath = "/";
                        break;
                    case 2: // the webvisu is for a 750-88x (path "/plc/")
                        _sPath = "/PLC/";
                        break;
                    case 3: // the webvisu is for an PFC (path "/webvisu/")
                        _sPath = "/webvisu/";
                        break;
                    case 4: // the webvisu is for an IPC (path ":8080/")
                        _sPath = ":8080/";
                        break;
                    default:
                        _sPath = "/";
                        break;
                }
                AppLogger.info("{0} got a WebVisu", new Object[]{_sIP});
                AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisuhtm, _sIP});
                _xWebvisujar = downloadURL(_xHTTPs, _sIP, _sPath, _sWebvisujar);
                if (_xWebvisujar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisujar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sWebvisujar});
                }
                _xMinmljar = downloadURL(_xHTTPs, _sIP, _sPath, _sMinmljar);
                if (_xMinmljar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sMinmljar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sMinmljar});
                }
            } else {
                AppLogger.info("{0} don't have a WebVisu", new Object[]{_sIP});
            }
        }

        _sIP = "192.168.1.1";
        _iHTTPs = checkHTTPs(_sIP);
        if (_iHTTPs >= 0) {
            boolean _xHTTPs = false;
            if (_iHTTPs == 1) {
                _xHTTPs = true;
            }
            AppLogger.info("Is {0} HTTPs: {1}", new Object[]{_sIP, _xHTTPs});
            _iWebvisuhtm = downloadWebVisu(_xHTTPs, _sIP, _sWebvisuhtm);
            AppLogger.info("{0} Webvisu type: {1}", new Object[]{_sIP, _iWebvisuhtm});
            if (_iWebvisuhtm != 0) {
                switch (_iWebvisuhtm) {
                    case 1: // the webvisu is direct (path "/")
                        _sPath = "/";
                        break;
                    case 2: // the webvisu is for a 750-88x (path "/plc/")
                        _sPath = "/PLC/";
                        break;
                    case 3: // the webvisu is for an PFC (path "/webvisu/")
                        _sPath = "/webvisu/";
                        break;
                    case 4: // the webvisu is for an IPC (path ":8080/")
                        _sPath = ":8080/";
                        break;
                    default:
                        _sPath = "/";
                        break;
                }
                AppLogger.info("{0} got a WebVisu", new Object[]{_sIP});
                AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisuhtm, _sIP});
                _xWebvisujar = downloadURL(_xHTTPs, _sIP, _sPath, _sWebvisujar);
                if (_xWebvisujar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisujar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sWebvisujar});
                }
                _xMinmljar = downloadURL(_xHTTPs, _sIP, _sPath, _sMinmljar);
                if (_xMinmljar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sMinmljar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sMinmljar});
                }
            } else {
                AppLogger.info("{0} don't have a WebVisu", new Object[]{_sIP});
            }
        }

        _sIP = "192.168.1.17";
        _iHTTPs = checkHTTPs(_sIP);
        if (_iHTTPs >= 0) {
            boolean _xHTTPs = false;
            if (_iHTTPs == 1) {
                _xHTTPs = true;
            }
            AppLogger.info("Is {0} HTTPs: {1}", new Object[]{_sIP, _xHTTPs});
            _iWebvisuhtm = downloadWebVisu(_xHTTPs, _sIP, _sWebvisuhtm);
            AppLogger.info("{0} Webvisu type: {1}", new Object[]{_sIP, _iWebvisuhtm});
            if (_iWebvisuhtm != 0) {
                switch (_iWebvisuhtm) {
                    case 1: // the webvisu is direct (path "/")
                        _sPath = "/";
                        break;
                    case 2: // the webvisu is for a 750-88x (path "/plc/")
                        _sPath = "/PLC/";
                        break;
                    case 3: // the webvisu is for an PFC (path "/webvisu/")
                        _sPath = "/webvisu/";
                        break;
                    case 4: // the webvisu is for an IPC (path ":8080/")
                        _sPath = ":8080/";
                        break;
                    default:
                        _sPath = "/";
                        break;
                }
                AppLogger.info("{0} got a WebVisu", new Object[]{_sIP});
                AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisuhtm, _sIP});
                _xWebvisujar = downloadURL(_xHTTPs, _sIP, _sPath, _sWebvisujar);
                if (_xWebvisujar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisujar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sWebvisujar});
                }
                _xMinmljar = downloadURL(_xHTTPs, _sIP, _sPath, _sMinmljar);
                if (_xMinmljar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sMinmljar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sMinmljar});
                }
            } else {
                AppLogger.info("{0} don't have a WebVisu", new Object[]{_sIP});
            }
        }

        _sIP = "192.193.10.70";
        _iHTTPs = checkHTTPs(_sIP);
        if (_iHTTPs >= 0) {
            boolean _xHTTPs = false;
            if (_iHTTPs == 1) {
                _xHTTPs = true;
            }
            AppLogger.info("Is {0} HTTPs: {1}", new Object[]{_sIP, _xHTTPs});
            _iWebvisuhtm = downloadWebVisu(_xHTTPs, _sIP, _sWebvisuhtm);
            AppLogger.info("{0} Webvisu type: {1}", new Object[]{_sIP, _iWebvisuhtm});
            if (_iWebvisuhtm != 0) {
                switch (_iWebvisuhtm) {
                    case 1: // the webvisu is direct (path "/")
                        _sPath = "/";
                        break;
                    case 2: // the webvisu is for a 750-88x (path "/plc/")
                        _sPath = "/PLC/";
                        break;
                    case 3: // the webvisu is for an PFC (path "/webvisu/")
                        _sPath = "/webvisu/";
                        break;
                    case 4: // the webvisu is for an IPC (path ":8080/")
                        _sPath = ":8080/";
                        break;
                    default:
                        _sPath = "/";
                        break;
                }
                AppLogger.info("{0} got a WebVisu", new Object[]{_sIP});
                AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisuhtm, _sIP});
                _xWebvisujar = downloadURL(_xHTTPs, _sIP, _sPath, _sWebvisujar);
                if (_xWebvisujar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisujar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sWebvisujar});
                }
                _xMinmljar = downloadURL(_xHTTPs, _sIP, _sPath, _sMinmljar);
                if (_xMinmljar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sMinmljar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sMinmljar});
                }
            } else {
                AppLogger.info("{0} don't have a WebVisu", new Object[]{_sIP});
            }
        }

        _sIP = "10.210.44.23";
        _iHTTPs = checkHTTPs(_sIP);
        if (_iHTTPs >= 0) {
            boolean _xHTTPs = false;
            if (_iHTTPs == 1) {
                _xHTTPs = true;
            }
            AppLogger.info("Is {0} HTTPs: {1}", new Object[]{_sIP, _xHTTPs});
            _iWebvisuhtm = downloadWebVisu(_xHTTPs, _sIP, _sWebvisuhtm);
            AppLogger.info("{0} Webvisu type: {1}", new Object[]{_sIP, _iWebvisuhtm});
            if (_iWebvisuhtm != 0) {
                switch (_iWebvisuhtm) {
                    case 1: // the webvisu is direct (path "/")
                        _sPath = "/";
                        break;
                    case 2: // the webvisu is for a 750-88x (path "/plc/")
                        _sPath = "/PLC/";
                        break;
                    case 3: // the webvisu is for an PFC (path "/webvisu/")
                        _sPath = "/webvisu/";
                        break;
                    case 4: // the webvisu is for an IPC (path ":8080/")
                        _sPath = ":8080/";
                        break;
                    default:
                        _sPath = "/";
                        break;
                }
                AppLogger.info("{0} got a WebVisu", new Object[]{_sIP});
                AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisuhtm, _sIP});
                _xWebvisujar = downloadURL(_xHTTPs, _sIP, _sPath, _sWebvisujar);
                if (_xWebvisujar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisujar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sWebvisujar});
                }
                _xMinmljar = downloadURL(_xHTTPs, _sIP, _sPath, _sMinmljar);
                if (_xMinmljar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sMinmljar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sMinmljar});
                }
            } else {
                AppLogger.info("{0} don't have a WebVisu", new Object[]{_sIP});
            }
        }

        _sIP = "10.210.44.25";
        _iHTTPs = checkHTTPs(_sIP);
        if (_iHTTPs >= 0) {
            boolean _xHTTPs = false;
            if (_iHTTPs == 1) {
                _xHTTPs = true;
            }
            AppLogger.info("Is {0} HTTPs: {1}", new Object[]{_sIP, _xHTTPs});
            _iWebvisuhtm = downloadWebVisu(_xHTTPs, _sIP, _sWebvisuhtm);
            AppLogger.info("{0} Webvisu type: {1}", new Object[]{_sIP, _iWebvisuhtm});
            if (_iWebvisuhtm != 0) {
                switch (_iWebvisuhtm) {
                    case 1: // the webvisu is direct (path "/")
                        _sPath = "/";
                        break;
                    case 2: // the webvisu is for a 750-88x (path "/plc/")
                        _sPath = "/PLC/";
                        break;
                    case 3: // the webvisu is for an PFC (path "/webvisu/")
                        _sPath = "/webvisu/";
                        break;
                    case 4: // the webvisu is for an IPC (path ":8080/")
                        _sPath = ":8080/";
                        break;
                    default:
                        _sPath = "/";
                        break;
                }
                AppLogger.info("{0} got a WebVisu", new Object[]{_sIP});
                AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisuhtm, _sIP});
                _xWebvisujar = downloadURL(_xHTTPs, _sIP, _sPath, _sWebvisujar);
                if (_xWebvisujar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sWebvisujar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sWebvisujar});
                }
                _xMinmljar = downloadURL(_xHTTPs, _sIP, _sPath, _sMinmljar);
                if (_xMinmljar) {
                    AppLogger.info("{0} downloaded from: {1}", new Object[]{_sMinmljar, _sIP});
                } else {
                    AppLogger.info("{0} don't have the file {1}", new Object[]{_sIP, _sMinmljar});
                }
            } else {
                AppLogger.info("{0} don't have a WebVisu", new Object[]{_sIP});
            }
        }
    }

    // Author: AndreasSterbenz: InstallCertJFrame.java
    // Created on 22 September 2008, 13:21
    // Edit: Christophe ICARD
    private static class SavingTrustManager implements X509TrustManager {

        private final X509TrustManager _tmTrustManager;
        //private X509Certificate[] _certAcceptedIssuers;
        private volatile X509Certificate[] _certServerChain;

        SavingTrustManager(X509TrustManager tmTrustManager) {
            this._tmTrustManager = tmTrustManager;
        }

        // Return the captured server certificate chain
        public X509Certificate[] getServerChain() {

            X509Certificate[] chain = _certServerChain;

            return chain == null
                    ? new X509Certificate[0]
                    : chain.clone();
        }

        // Return trusted CA certificates
        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return _tmTrustManager.getAcceptedIssuers();
        }
        /*
        @Override
        public X509Certificate[] getAcceptedIssuers() {
        //    throw new UnsupportedOperationException();
        //    return new X509Certificate[0];
            return _certAcceptedIssuers.clone();
        }
        */

        @Override
        public void checkClientTrusted(
                X509Certificate[] chain,
                String authType) throws CertificateException {

            _tmTrustManager.checkClientTrusted(chain, authType);
        }
        /*
        @Override
        public void checkClientTrusted(final X509Certificate[] chain, final String authType)
                throws CertificateException {
            throw new UnsupportedOperationException();
        }
        */

        @Override
        public void checkServerTrusted(
                X509Certificate[] chain,
                String authType) throws CertificateException {

            // Save certificate chain before validation
            _certServerChain = chain == null ? null : chain.clone();

            // Perform normal Java certificate validation
            _tmTrustManager.checkServerTrusted(chain, authType);
        }
        /*
        @Override
        public void checkServerTrusted(final X509Certificate[] chain, final String authType)
                throws CertificateException {
            this._certAcceptedIssuers = Arrays.copyOf(chain, chain.length);
            _tmTrustManager.checkServerTrusted(chain, authType);
        }
        */
    }
}
