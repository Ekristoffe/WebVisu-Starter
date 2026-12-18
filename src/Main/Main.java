package Main;

import WebVisuClass.AppletParameter;
import WebVisuClass.AppLogger;
import WebVisuClass.CreateConf;
import WebVisuClass.HTTP_HTTPs;
import WebVisuClass.NetworkAddress;
import WebVisuClass.LocalFiles;
import WebVisuClass.ParseApplet;
import WebVisuClass.Ping;
import WebVisuClass.RunJavaWebVisu;
import WebVisuClass.Version;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;

import javax.swing.SwingUtilities;

public class Main {

    private static final String WEBVISU_JAR = "webvisu.jar";
    private static final String MINML_JAR = "minml.jar";
    
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                LocalFiles.cleanFiles("webclient_conf.ini");
              }
        });
        
        if (args != null) {
            int _iLength = args.length;
            if (_iLength == 0) {
                // Java Swing GUI mode
                SwingUtilities.invokeLater(() -> {
                    MainSwing _MainSwing = new MainSwing();
                    _MainSwing.setVisible(true);
                });
            } else {
                // Default logging level
                Level logLevel = Level.INFO;
                List<String> argslist = Arrays.asList(args);
                if (argslist.contains("-h") || argslist.contains("--h")) {
                    Version.help();
                } else if (argslist.contains("-v")) {
                    Version.version();
                } else if (argslist.contains("-c")) {
                    Version.changeLog();
                } else {
                    if (argslist.contains("-l")) {
                        String value = argslist.get(argslist.indexOf("-l") + 1)
                                        .trim()
                                        .toUpperCase(Locale.ROOT);
                        System.out.println("Level: " + value);

                        try {
                            logLevel = Level.parse(value);
                        } catch (IllegalArgumentException e) {
                            System.err.println(
                                "Invalid log level: " + value
                                + ". Using INFO."
                            );
                        }
                    }
                    if (argslist.contains("-ip")) {
                        int _iIP = argslist.indexOf("-ip") + 1;
                        if (_iLength > _iIP) {
                            boolean _xNoPing = false;
                            if (argslist.contains("-np")) {
                                _xNoPing = true;
                            }
                            // Configure application logger
                            AppLogger.setLevel(logLevel);
                            if (argslist.contains("-visu")) {
                                int _iVISU = argslist.indexOf("-visu") + 1;
                                if (_iLength > _iVISU) {
                                    run(argslist.get(_iIP), argslist.get(_iVISU), _xNoPing);
                                } else {
                                    Version.help();
                                }
                            } else {
                                run(argslist.get(_iIP), null, _xNoPing);
                            }
                        } else {
                            Version.help();
                        }
                    } else {
                        // Java Swing GUI mode
                        SwingUtilities.invokeLater(() -> {
                            MainSwing _MainSwing = new MainSwing();
                            _MainSwing.setVisible(true);
                        });
                    }
                }
                System.out.println("Press any key + \"Enter\" to exit.");
                try {
                    System.in.read();
                } catch (IOException ex) {
                    AppLogger.severe(null, ex);
                }
                Runtime.getRuntime().exit(0);
            }
        } else {
            Runtime.getRuntime().exit(0);    
        }
    }
    
    /**
     * @param sAddress the Network address
     * @param sVisu the WebVisu to call
     * @param xNoPing disable the automatic ping function
     */
    public static void run(String sAddress, String sVisu, boolean xNoPing) {

        String _sPath = "/PLC/";
        String _sIP;
        int _iPort = 0;
        String _sPage;
        _iPort = NetworkAddress.portSplitter(sAddress);
        _sIP = NetworkAddress.addressResolver(sAddress);
        _sPage = NetworkAddress.pageSplitter(sAddress);
        if (NetworkAddress.addressChecker(_sIP)) {
            int _iTimeout = 0;
            if (xNoPing || Ping.isReachable(_sIP, _iTimeout)) {
                int _iHTTPs = 0;
                String _sHost = _sIP;
                if (_iPort != 0) {
                    _sHost = _sIP + ":" + Integer.toString(_iPort);
                }
                _iHTTPs = HTTP_HTTPs.checkHTTPs(_sHost);
                if (_iHTTPs >= 0) {
                    boolean _xHTTPs = false;
                    if (_iHTTPs == 1) {
                        _xHTTPs = true;
                    }
                    int _iWebvisu = 0;
                    _iWebvisu = HTTP_HTTPs.downloadWebVisu(_xHTTPs, _sHost, _sPage);
                    switch (_iWebvisu) {
                        case -1: // the webvisu is a HTML5 webvisu)
                            AppLogger.warning("HTML5 webvisu detected at ''{0}'' ({1})!", new Object[]{sAddress, _sIP});
                            return;
                        case 0: // the webvisu is direct (port 80, path "/")
                            AppLogger.warning("No webvisu at ''{0}'' ({1})!", new Object[]{sAddress, _sIP});
                            return;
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
                            if (_iPort != 0) {
                                _sPath = "/";
                                _sHost = _sIP + ":" + Integer.toString(_iPort);
                            }
                            break;
                        default: // Unknown
                            AppLogger.warning("Cannot define ''{0}'' ({1})!", new Object[]{sAddress, _sIP});
                            return;
                    }
                    if (!LocalFiles.checkFile(WEBVISU_JAR)) {
                        HTTP_HTTPs.downloadURL(_xHTTPs, _sHost, _sPath, WEBVISU_JAR);
                    }
                    if (!LocalFiles.checkFile(MINML_JAR)) {
                        HTTP_HTTPs.downloadURL(_xHTTPs, _sHost, _sPath, MINML_JAR);
                    }

                    //Create a new list of station to be filled by CSV file data 
                    ArrayList<AppletParameter> alAppletParameter;

                    alAppletParameter = ParseApplet.parseHtmFile(_sPage);

                    CreateConf.writeConfFile(_xHTTPs, _sHost, _sPath, sVisu, alAppletParameter);

                    LocalFiles.cleanFiles(_sPage);
                    
                    //RunJavaWebVisu.runJavaWebVisu(_xHTTPs, _sIP);
                    RunJavaWebVisu.runJavaWebVisu(_sIP);

                } else {
                    if (_iHTTPs == -1) {
                        AppLogger.warning("HTTP/HTTPs not supported at ''{0}'' ({1})!", new Object[]{sAddress, _sIP});
                    } else {
                        if (_iHTTPs == -2) {
                            AppLogger.warning("HTTPs certificate installation failed for ''{0}'' ({1})!", new Object[]{sAddress, _sIP});
                        } else {
                            if (_iHTTPs == -3) {
                                AppLogger.warning("HTTPs certificate invalid for ''{0}'' ({1})!", new Object[]{sAddress, _sIP});
                            }
                        }
                    }
                }
            } else {
                AppLogger.warning("Network Address ''{0}'' ({1}) unreachable!", new Object[]{sAddress, _sIP});
            }
        } else {
            AppLogger.warning("Network Address ''{0}'' incorrect!", sAddress);
        }
    }
}
