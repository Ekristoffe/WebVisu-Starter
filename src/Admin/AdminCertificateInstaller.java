package Admin;

import WebVisuClass.AppLogger;
import WebVisuClass.HTTP_HTTPs;

public class AdminCertificateInstaller {

    public static void main(String[] args) {

        if (args.length != 2) {
            AppLogger.warning("Wrong arguments: {0}", args.toString());
            System.exit(1);
        }

        try {
            HTTP_HTTPs.addPemToCacerts(args[0], args[1]);
            System.exit(0);

        } catch (Exception e) {
            AppLogger.severe("Call failed: {0}", e.toString());
            System.exit(1);
        }
    }
}
