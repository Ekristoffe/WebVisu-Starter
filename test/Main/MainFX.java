package Main;

import WebVisuClass.AppletParameter;
import WebVisuClass.CreateConf;
import WebVisuClass.HTTP_HTTPs;
import WebVisuClass.NetworkAddress;
import WebVisuClass.LocalFiles;
import WebVisuClass.ParseApplet;
import WebVisuClass.Ping;
import WebVisuClass.RunJavaWebVisu;
import WebVisuClass.Version;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainFX extends Application {

    private static final Logger LOGGER = Logger.getLogger(MainFX.class.getName());

    private static final String WEBVISU_JAR = "webvisu.jar";
    private static final String MINML_JAR = "minml.jar";

    private TextField ipAddressTextField;
    private Button submitButton;
    private Label actionStatusText;
    private ProgressBar actionStatusProgress;
    private CheckBox noPingCheckBox;

    @Override
    public void start(Stage primaryStage) {
        // Window Title & Icon
        primaryStage.setTitle("WebVisu Starter " + Version.version());
        primaryStage.setResizable(false);
        
        InputStream iconStream = getClass().getResourceAsStream("/Resources/icons8-applet-96.png");
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }

        // Row 1: IP Address Label + TextField
        Label jLabel1 = new Label("IP Address:");
        jLabel1.setPrefSize(67, 25);
        jLabel1.setStyle("-fx-text-fill: #3c3f41;");

        ipAddressTextField = new TextField();
        ipAddressTextField.setPrefSize(150, 25);
        ipAddressTextField.setTooltip(new Tooltip("URL of the WebVisu, update it with the IP address of the controller"));
        ipAddressTextField.setStyle(
            "-fx-text-fill: #2196f3;" +
            "-fx-background-color: #ffffff;" +
            "-fx-border-color: #3c3f41;" +
            "-fx-border-radius: 3;" +
            "-fx-padding: 0 5 0 5;"
        );

        HBox row1 = new HBox(12, jLabel1, ipAddressTextField);
        row1.setAlignment(Pos.CENTER_LEFT);

        // Row 2: Ping Req. Label + Custom Icon CheckBox + Spacer + Start Button
        Label jLabel2 = new Label("Ping Req.:");
        jLabel2.setPrefSize(67, 25);
        jLabel2.setStyle("-fx-text-fill: #3c3f41;");

        noPingCheckBox = createCustomCheckBox();

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        submitButton = new Button("Start");
        submitButton.setPrefSize(65, 25);
        submitButton.setStyle(
            "-fx-background-color: #ffffff;" +
            "-fx-text-fill: #3c3f41;" +
            "-fx-border-color: #3c3f41;" +
            "-fx-border-radius: 3;" +
            "-fx-cursor: hand;"
        );
        submitButton.setOnAction(e -> handleStartAction());

        HBox row2 = new HBox(12, jLabel2, noPingCheckBox, spacer, submitButton);
        row2.setAlignment(Pos.CENTER_LEFT);

        // Row 3: Status Label
        actionStatusText = new Label("");
        actionStatusText.setPrefHeight(25);
        actionStatusText.setMaxWidth(Double.MAX_VALUE);
        actionStatusText.setStyle("-fx-text-fill: #2196f3;");

        // Row 4: Progress Bar
        actionStatusProgress = new ProgressBar(ProgressBar.INDETERMINATE_PROGRESS);
        actionStatusProgress.setPrefHeight(16);
        actionStatusProgress.setMaxWidth(Double.MAX_VALUE);
        actionStatusProgress.setVisible(false);
        actionStatusProgress.setManaged(false); // Prevents taking up empty space when hidden
        actionStatusProgress.setStyle("-fx-accent: #3c3f41;");

        // Main Root Container (Matches your 30px padding and white background)
        VBox root = new VBox(10, row1, row2, actionStatusText, actionStatusProgress);
        root.setPadding(new Insets(30, 30, 22, 30));
        root.setStyle("-fx-background-color: #ffffff;");

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.show();
    }

    /**
     * Replicates Swing's setIcon / setSelectedIcon behavior using an ImageView graphic.
     */
    private CheckBox createCustomCheckBox() {
        CheckBox checkBox = new CheckBox();
        checkBox.setPrefSize(25, 25);
        checkBox.setAlignment(Pos.CENTER);

        InputStream uncheckedStream = getClass().getResourceAsStream("/Resources/icons8-unchecked-checkbox-32.png");
        InputStream checkedStream = getClass().getResourceAsStream("/Resources/icons8-checked-checkbox-32.png");

        if (uncheckedStream != null && checkedStream != null) {
            Image uncheckedImg = new Image(uncheckedStream, 20, 20, true, true);
            Image checkedImg = new Image(checkedStream, 20, 20, true, true);
            ImageView iconView = new ImageView(uncheckedImg);

            // Hide default JavaFX box and show custom PNGs
            checkBox.getStyleClass().add("custom-checkbox");
            checkBox.setGraphic(iconView);
            checkBox.setStyle("-fx-padding: 0; -fx-background-color: transparent;");

            checkBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                iconView.setImage(isSelected ? checkedImg : uncheckedImg);
            });
        }
        return checkBox;
    }

    private void handleStartAction() {
        String _sAddress = ipAddressTextField.getText();
        boolean _xPing = noPingCheckBox.isSelected();

        Task<Void> backgroundTask = new Task<>() {
            @Override
            protected Void call() {
                String _sPath = "/PLC/";
                int _iPort = NetworkAddress.portSplitter(_sAddress);
                String _sIP = NetworkAddress.addressResolver(_sAddress);
                String _sPage = NetworkAddress.pageSplitter(_sAddress);

                if (NetworkAddress.addressChecker(_sIP)) {
                    int _iTimeout = 0;
                    updateMessage("Testing communication.");

                    if (!(_xPing) || Ping.isReachable(_sIP, _iTimeout)) {
                        updateMessage("Detecting protocol.");
                        String _sHost = _sIP;
                        if (_iPort != 0) {
                            _sHost = _sIP + ":" + _iPort;
                        }

                         _xHTTPs = HTTP_HTTPs.checkHTTPs(_sHost);
                        if (_xHTTPs != null) {
                            updateMessage("Downloading \"" + _sPage + "\".");
                            int _iWebvisu = HTTP_HTTPs.downloadWebVisu(_xHTTPs, _sHost, _sPage);

                            switch (_iWebvisu) {
                                case -1:
                                    AppLogger.warning("HTML5 webvisu detected at ''{0}'' ({1})!", new Object[]{_sAddress, _sIP});
                                    updateMessage("HTML5 webvisu detected!");
                                    return null;
                                case 0:
                                    AppLogger.warning("No webvisu at ''{0}'' ({1})!", new Object[]{_sAddress, _sIP});
                                    updateMessage("No WebVisu to display!");
                                    return null;
                                case 1:
                                    _sPath = "/";
                                    break;
                                case 2:
                                    _sPath = "/PLC/";
                                    break;
                                case 3:
                                    _sPath = "/webvisu/";
                                    break;
                                case 4:
                                    _sPath = ":8080/";
                                    if (_iPort != 0) {
                                        _sPath = "/";
                                        _sHost = _sIP + ":" + _iPort;
                                    }
                                    break;
                                default:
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

                            ArrayList<AppletParameter> alAppletParameter = ParseApplet.parseHtmFile(_sPage);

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
			}
		};
		// Bind UI controls safely to the background Task
		submitButton.setDisable(true);
		actionStatusProgress.setVisible(true);
		actionStatusProgress.setManaged(true);
		actionStatusText.textProperty().bind(backgroundTask.messageProperty());
		primaryStageResizeHelper();
		backgroundTask.setOnSucceeded(e -> cleanupAfterTask());
		backgroundTask.setOnFailed(e -> {
			LOGGER.log(Level.SEVERE, "Background task failed", backgroundTask.getException());
			cleanupAfterTask();
		});
		Thread thread = new Thread(backgroundTask);
		thread.setDaemon(true);
		thread.start();
	}
	private void cleanupAfterTask() {
		actionStatusText.textProperty().unbind();
		submitButton.setDisable(false);
		actionStatusProgress.setVisible(false);
		actionStatusProgress.setManaged(false);
		primaryStageResizeHelper();
	}
	private void primaryStageResizeHelper() {
		if (submitButton.getScene() != null && submitButton.getScene().getWindow() != null) {
			submitButton.getScene().getWindow().sizeToScene();
		}
	}
	public static void main(String[] args) {
		launch(args);
	}
}
