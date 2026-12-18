package WebVisuClass;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class Ping {

    public static boolean isReachable(String sIP, int iTimeout) {
        int _iTimeout = 0;

        if (iTimeout == 0) {
            _iTimeout = 10000;
        } else {
            _iTimeout = iTimeout;
        }

        try {
            InetAddress inet = InetAddress.getByName(sIP);

            boolean _xReachable = false;
            _xReachable = inet.isReachable(_iTimeout);
            return _xReachable;
        } catch (UnknownHostException ex) {
            AppLogger.severe(ex.toString(), ex);
            return false;
        } catch (IOException ex) {
            AppLogger.severe(ex.toString(), ex);
            return false;
        }

    }

    public static void main(String[] args) {
        String _sIP;
        _sIP = "192.168.0.1";
        AppLogger.info("Is {0} Available: {1}", new Object[]{_sIP, isReachable(_sIP, 1000)});
        _sIP = "192.168.0.2";
        AppLogger.info("Is {0} Available: {1}", new Object[]{_sIP, isReachable(_sIP, 1000)});
        _sIP = "192.168.0.3";
        AppLogger.info("Is {0} Available: {1}", new Object[]{_sIP, isReachable(_sIP, 1000)});
        _sIP = "192.168.0.4";
        AppLogger.info("Is {0} Available: {1}", new Object[]{_sIP, isReachable(_sIP, 1000)});
        _sIP = "192.168.1.1";
        AppLogger.info("Is {0} Available: {1}", new Object[]{_sIP, isReachable(_sIP, 1000)});
        _sIP = "192.168.1.2";
        AppLogger.info("Is {0} Available: {1}", new Object[]{_sIP, isReachable(_sIP, 1000)});
        _sIP = "192.168.1.3";
        AppLogger.info("Is {0} Available: {1}", new Object[]{_sIP, isReachable(_sIP, 1000)});
        _sIP = "192.168.1.4";
        AppLogger.info("Is {0} Available: {1}", new Object[]{_sIP, isReachable(_sIP, 1000)});
    }
}
