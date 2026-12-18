package Main;
import WebVisuClass.*;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainController {
    private static final Logger LOGGER = Logger.getLogger(MainController.class.getName());
    private static final String WEBVISU_JAR = "webvisu.jar";
    private static final String MINML_JAR = "minml.jar";
    @FXML private TextField IP_Address_TextField;
    @FXML private Button Submit_Button;
    @FXML private Label Action_Status_Text;
    @FXML private ProgressBar Action_Status_Progress;
    @FXML private CheckBox No_Ping_CheckBox;

    @FXML private void initialize() {
        IP_Address_TextField.clear();
        Action_Status_Text.setText("");
        Action_Status_Progress.setVisible(false);
    }
    @FXML private void onStart() {
        final String address = IP_Address_TextField.getText();
        final boolean skipPing = No_Ping_CheckBox.isSelected();
        Submit_Button.setDisable(true);
        Action_Status_Text.setText("");
        Action_Status_Progress.setProgress(-1);
        Action_Status_Progress.setVisible(true);
        Task<Void> task = new Task<>() {
            @Override protected Void call() {
                try {
                String _sAddress = address;
                 _xPing = skipPing;

                String _sPath = "/PLC/";

                String _sIP;
                int _iPort;
                String _sPage;
                _iPort = NetworkAddress.portSplitter(_sAddress);
                _sIP = NetworkAddress.addressResolver(_sAddress);
                _sPage = NetworkAddress.pageSplitter(_sAddress);
                if (NetworkAddress.addressChecker(_sIP)) {
                    int _iTimeout = 0;
                    updateMessage("Testing communication.");
                    if (!(_xPing) || Ping.isReachable(_sIP, _iTimeout)) {
                         _xHTTPs;
                        updateMessage("Detecting protocol.");
                        String _sHost = _sIP;
                        if (_iPort != 0) {
                            _sHost = _sIP + ":" + Integer.toString(_iPort);
                        }
                        _xHTTPs = HTTP_HTTPs.checkHTTPs(_sHost);
                        if (_xHTTPs != null) {
                            int _iWebvisu;
                            updateMessage("Downloading \"" + _sPage + "\".");
                            _iWebvisu = HTTP_HTTPs.downloadWebVisu(_xHTTPs, _sHost, _sPage);
                            switch (_iWebvisu) {
                                case -1: // the webvisu is a HTML5 webvisu)
                                    AppLogger.warning("HTML5 webvisu detected at ''{0}'' ({1})!", new Object[]{_sAddress, _sIP});
                                    updateMessage("HTML5 webvisu detected!");
                                    return null;
                                case 0: // the webvisu is direct (port 80, path "/")
                                    AppLogger.warning("No webvisu at ''{0}'' ({1})!", new Object[]{_sAddress, _sIP});
                                    updateMessage("No WebVisu to display!");
                                    return null;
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
                                    AppLogger.warning("Cannot define ''{0}'' ({1})!", new Object[]{_sAddress, _sIP});
                                    return null;
                            }
                            if (!LocalFiles.checkFile(WEBVISU_JAR)) {
                                updateMessage("Downloading \"" + WEBVISU_JAR + "\".");
                                HTTP_HTTPs.downloadURL(_xHTTPs, _sHost, _sPath, WEBVISU_JAR);
                            }
                            if (!LocalFiles.checkFile(MINML_JAR)) {
                                updateMessage("Downloading \"" + MINML_JAR + "\".");
                                HTTP_HTTPs.downloadURL(_xHTTPs, _sHost, _sPath, MINML_JAR);
                            }

                            //Create a new list of station to be filled by CSV file data 
                            ArrayList<AppletParameter> alAppletParameter;

                            alAppletParameter = ParseApplet.parseHtmFile(_sPage);

                            updateMessage("Creating \"webclient_conf.ini\".");
                            CreateConf.writeConfFile(_xHTTPs, _sHost, _sPath, null, alAppletParameter);

                            updateMessage("Starting the WebVisu.");
                            
                            LocalFiles.cleanFiles(_sPage);
                            
                            RunJavaWebVisu.runJavaWebVisu(_xHTTPs, _sIP);

                            updateMessage("Done.");
                        } else {
                            AppLogger.warning("HTTP/HTTPs not supported at ''{0}'' ({1})!", new Object[]{_sAddress, _sIP});
                            updateMessage("HTTP/HTTPs not supported!");
                        }
                    } else {
                        AppLogger.warning("Network Address ''{0}'' ({1}) unreachable!!", new Object[]{_sAddress, _sIP});
                        updateMessage("Network Address unreachable!");
                    }
                } else {
                    AppLogger.warning("Network Address ''{0}'' incorrect!", _sAddress);
                    updateMessage("Incorrect Network Address!");
                }
                return null;
                } catch (Exception ex) {
                    LOGGER.log(Level.SEVERE, "WebVisu startup failed", ex);
                    updateMessage("Error: " + ex.getMessage());
                    return null;
                }
            }
        };
        Action_Status_Text.textProperty().bind(task.messageProperty());
        task.setOnSucceeded(e -> finish());
        task.setOnFailed(e -> finish());
        task.setOnCancelled(e -> finish());
        Thread worker = new Thread(task, "webvisu-starter");
        worker.setDaemon(true);
        worker.start();
    }
    private void finish() {
        Action_Status_Text.textProperty().unbind();
        Submit_Button.setDisable(false);
        Action_Status_Progress.setVisible(false);
    }
}
