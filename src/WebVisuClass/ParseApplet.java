package WebVisuClass;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class ParseApplet {

    private static final String APPLET_START = "<APPLET";
    private static final String APPLET_NAME = "name=";
    private static final String APPLET_VALUE = "value=";
    private static final String APPLET_SEPARATOR = "\"";

    public static ArrayList<AppletParameter> parseHtmFile(String sPage) {

        BufferedReader _brFileReader = null;

        //Create a new list of station to be filled by CSV file data 
        ArrayList<AppletParameter> alAppletParameter = new ArrayList<>();

        try {
            String _sLine;

            //Create the file reader
            _brFileReader = new BufferedReader(new FileReader(sPage));

            int _iAppletStart = 0;
            int _iLineIndex = 0;
            int _iObjectIndex = 0;
            int _iStart = 0;
            int _iEnd = 0;
            String _sName;
            String _sValue;
            boolean _xAppletFound = false;
            boolean _xLineScanned = false;
            _xAppletFound = false;
            _sName = "";

            //Read the file line by line starting from the second line
            _sLine = _brFileReader.readLine();
            while (_sLine != null) {
                _iAppletStart = _sLine.indexOf(APPLET_START);
                if (_iAppletStart != -1) {
                    _xAppletFound = true;
                }
                if (_xAppletFound) {
                    _iLineIndex = 0;
                    _xLineScanned = false;
                    while (!_xLineScanned) {
                        _xLineScanned = true;
                        _iObjectIndex = _sLine.indexOf(APPLET_NAME, _iLineIndex);
                        if (_iObjectIndex != -1) {
                            _xLineScanned = false;
                            _iStart = _sLine.indexOf(APPLET_SEPARATOR, _iObjectIndex) + 1;
                            _iEnd = _sLine.indexOf(APPLET_SEPARATOR, _iStart);
                            _sName = _sLine.substring(_iStart, _iEnd);
                            _iLineIndex = _iEnd + 1;
                        }
                        _iObjectIndex = _sLine.indexOf(APPLET_VALUE, _iLineIndex);
                        if (_iObjectIndex != -1) {
                            _xLineScanned = false;
                            _iStart = _sLine.indexOf(APPLET_SEPARATOR, _iObjectIndex) + 1;
                            _iEnd = _sLine.indexOf(APPLET_SEPARATOR, _iStart);
                            _sValue = _sLine.substring(_iStart, _iEnd);
                            _iLineIndex = _iEnd + 1;
                            if (!_sValue.contains(",")) {
                                //Create a new student object and fill his data
                                AppletParameter _station = new AppletParameter(_sName, _sValue);
                                alAppletParameter.add(_station);
                            }
                        }
                    }
                }
                _sLine = _brFileReader.readLine();
            }
        } catch (FileNotFoundException ex) {
            AppLogger.severe(ex.toString(), ex);
        } catch (IOException ex) {
            AppLogger.severe(ex.toString(), ex);
        } finally {
            if (_brFileReader != null) {
                try {
                    _brFileReader.close();
                } catch (IOException ex) {
                    AppLogger.severe(ex.toString(), ex);
                }
            }
        }

        return alAppletParameter;

    }

    public static void main(String[] args) {
        String _sPage = "webvisu.htm";
        parseHtmFile(_sPage);
    }
}
