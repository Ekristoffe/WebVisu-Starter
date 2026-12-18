package WebVisuClass;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;

public class NetworkAddress {
    /*
    public static String pageSplitter(String sAddress) {
        try {
            String[] _Split = sAddress.split("/");
            if (_Split.length < 2) {
                return "webvisu.htm";
            }
            String _sPage = _Split[_Split.length - 1];
            _Split = _sPage.split("\\.");
            if (_Split.length != 2) {
                return "webvisu.htm";
            }
            return _sPage;
        } catch (NumberFormatException ex) {
            AppLogger.severe(ex.toString(), ex);
            return null;
        }
    }
    */
    public static String pageSplitter(String sAddress) {

        if (sAddress == null || sAddress.isEmpty()) {
            return "webvisu.htm";
        }

        int _iLastSlash = sAddress.lastIndexOf('/');

        if (_iLastSlash < 0 || _iLastSlash == sAddress.length() - 1 || _iLastSlash == sAddress.lastIndexOf("://") + 2) {
            return "webvisu.htm";
        }

        String _sPage = sAddress.substring(_iLastSlash + 1);

        int _iFirstDot = _sPage.indexOf('.');
        int _iLastDot = _sPage.lastIndexOf('.');

        if (_iFirstDot <= 0 || _iFirstDot != _iLastDot
                || _iLastDot == _sPage.length() - 1) {
            return "webvisu.htm";
        }

        return _sPage;
    }
    /*
    public static int portSplitter(String sAddress) {
        try {
            String[] _Split = sAddress.split(":");
            if (_Split.length != 2) {
                return 0;
            }
            String _sPort = _Split[1];
            _Split = _sPort.split("/");
            if (_Split.length >= 2) {
                int _iPort = Integer.parseInt(_Split[0]);
                return _iPort;
            }
            int _iPort = Integer.parseInt(_sPort);
            return _iPort;
        } catch (NumberFormatException ex) {
            AppLogger.severe(ex.toString(), ex);
            return 0;
        }
    }
    */
    public static int portSplitter(String sAddress) {

        if (sAddress == null || sAddress.trim().isEmpty()) {
            return 0;
        }

        try {
            String _sAddress = sAddress.trim();

            if (!_sAddress.contains("://")) {
                _sAddress = "http://" + _sAddress;
            }

            URI _URI = new URI(_sAddress);

            int _iPort = _URI.getPort();

            if (_iPort < 1 || _iPort > 65535) {
                return 0;
            }

            return _iPort;

        } catch (URISyntaxException ex) {
            AppLogger.warning("Invalid address: {0}", sAddress);
            return 0;
        }
    }
    /*
    public static String addressResolver(String sAddress) {
        try {
            String[] _Split = sAddress.split("/");
            String _sHost = _Split[0];
            _Split = _sHost.split(":");
            _sHost = _Split[0];
            InetAddress ipAddress = InetAddress.getByName(_sHost);
            String _sAddress = ipAddress.getHostAddress();
            return _sAddress;
        } catch (UnknownHostException ex) {
            AppLogger.severe(ex.toString(), ex);
            return null;
        }
    }
    */
    public static String addressResolver(String sAddress) {

        if (sAddress == null || sAddress.trim().isEmpty()) {
            return null;
        }

        try {
            String _sAddress = sAddress.trim();

            // Support addresses without http:// or https://
            if (!_sAddress.contains("://")) {
                _sAddress = "http://" + _sAddress;
            }

            URI _URI = new URI(_sAddress);

            String _sHost = _URI.getHost();

            if (_sHost == null || _sHost.isEmpty()) {
                AppLogger.warning("Invalid hostname: {0}", sAddress);
                return null;
            }

            InetAddress ipAddress = InetAddress.getByName(_sHost);

            return ipAddress.getHostAddress();

        } catch (URISyntaxException | UnknownHostException ex) {

            AppLogger.warning(
                "Cannot resolve address {0}: {1}",
                sAddress,
                ex.toString()
            );

            return null;
        }
    }
    /*
    public static boolean addressChecker(String sAddress) {
        
        try {
            if (sAddress == null || sAddress.isEmpty()) {
                return false;
            }

            if (sAddress.endsWith(".")) {
                return false;
            }

            if (sAddress.startsWith(".")) {
                return false;
            }

            String[] _Parts = sAddress.split("\\.");
            if (_Parts.length != 4) {
                return false;
            }

            int _i0 = Integer.parseInt(_Parts[0]);
            if ((_i0 < 1) || (_i0 > 254)) {
                return false;
            }

            int _i1 = Integer.parseInt(_Parts[1]);
            if ((_i1 < 0) || (_i1 > 254)) {
                return false;
            }

            int _i2 = Integer.parseInt(_Parts[2]);
            if ((_i2 < 0) || (_i2 > 254)) {
                return false;
            }

            int _i3 = Integer.parseInt(_Parts[3]);
            return ((_i3 >= 1) && (_i3 <= 254));

        } catch (NumberFormatException nfe) {
            AppLogger.severe(nfe.toString(), nfe);
            return false;
        }
    }
    */
    public static boolean addressChecker(String sAddress) {
        
        if (sAddress == null || sAddress.isEmpty()) {
            return false;
        }

        if (sAddress.endsWith(".")) {
            return false;
        }

        if (sAddress.startsWith(".")) {
            return false;
        }

        String[] _Parts = sAddress.split("\\.", -1);
        if (_Parts.length != 4) {
            return false;
        }
        try {
            for (int _iLoop = 0; _iLoop < 4; _iLoop++) {

                int _iValue = Integer.parseInt(_Parts[_iLoop]);

                int _iMin = (_iLoop == 0 || _iLoop == 3) ? 1 : 0;
                int _iMax = 254;

                if (_iValue < _iMin || _iValue > _iMax) {
                    return false;
                }
            }
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public static void main(String[] args) {

        String _sAddress, _sIP, _sPage;
        int _iPort = 0;
        
        // No http, no port, no page
        _sAddress = "google.com";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "www.google.com";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "www.free.fr";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = ".192.168.1.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.168.1.1.";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.0.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.0.0";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "0.0.0.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "255.0.0.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.255.0.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.255.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "192.0.0.255";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "192.0.0";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        
        // With http, no port, no page
        _sAddress = "http://google.com";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://www.google.com";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://www.free.fr";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://.192.168.1.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.168.1.1.";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.0.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.0.0";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://0.0.0.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://255.0.0.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.255.0.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.255.1";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "http://192.0.0.255";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "http://192.0.0";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        
        // No http, with port, no page
        _sAddress = "google.com:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "www.google.com:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "www.free.fr:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = ".192.168.1.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.168.1.1.:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.0.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.0.0:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "0.0.0.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "255.0.0.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.255.0.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.255.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "192.0.0.255:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "192.0.0:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        
        // With http, with port, no page
        _sAddress = "http://google.com:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://www.google.com:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://www.free.fr:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://.192.168.1.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.168.1.1.:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.0.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.0.0:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://0.0.0.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://255.0.0.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.255.0.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.255.1:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "http://192.0.0.255:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "http://192.0.0:8081";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});


        
        
        // No http, no port, with page
        _sAddress = "google.com/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "www.google.com/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "www.free.fr/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = ".192.168.1.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.168.1.1./visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.0.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.0.0/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "0.0.0.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "255.0.0.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.255.0.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.255.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "192.0.0.255/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "192.0.0/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        
        // With http, no port, with page
        _sAddress = "http://google.com/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://www.google.com/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://www.free.fr/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://.192.168.1.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.168.1.1./visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.0.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.0.0/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://0.0.0.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://255.0.0.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.255.0.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.255.1/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "http://192.0.0.255/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "http://192.0.0/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        
        // No http, with port, with page
        _sAddress = "google.com:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "www.google.com:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "www.free.fr:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = ".192.168.1.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.168.1.1.:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.0.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.0.0:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "0.0.0.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "255.0.0.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.255.0.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "192.0.255.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "192.0.0.255:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "192.0.0:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        
        // With http, with port, with page
        _sAddress = "http://google.com:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://www.google.com:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://www.free.fr:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://.192.168.1.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.168.1.1.:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.0.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.0.0:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://0.0.0.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://255.0.0.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.255.0.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});
        
        _sAddress = "http://192.0.255.1:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "http://192.0.0.255:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

        _sAddress = "http://192.0.0:8081/visuweb/visuvisu.htm";
        _sIP = addressResolver(_sAddress);
        _iPort = portSplitter(_sAddress);
        _sPage = pageSplitter(_sAddress);
        AppLogger.info("Is {0} a valid IP: {1},  a Port: {2},  a Page: {3}\r\n", new Object[]{_sAddress, addressChecker(_sIP), Integer.toString(_iPort), _sPage});

    }

}
