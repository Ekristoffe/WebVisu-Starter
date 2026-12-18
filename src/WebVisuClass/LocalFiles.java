package WebVisuClass;

import java.io.File;

public class LocalFiles {

    public static boolean checkFile(String sFilename) {
        File _fFile = new File(sFilename);
        return (_fFile.exists() && !_fFile.isDirectory());
    }

    public static void cleanFiles(String sFilename) {
        File _fFile = new File(sFilename);
        if (_fFile.exists() && !_fFile.isDirectory()) {
            AppLogger.fine("Delete: {0}", sFilename);
            _fFile.delete();
        }
    }

    public static void main(String[] args) {

        boolean _xWebvisuhtm = false;
        boolean _xWebvisujar = false;
        boolean _xMinmljar = false;
        String _sWebvisuhtm = "webvisu.htm"; //needs to be replaced with local file path
        String _sWebvisujar = "webvisu.jar"; //needs to be replaced with local file path
        String _sMinmljar = "minml.jar"; //needs to be replaced with local file path
        _xWebvisuhtm = checkFile(_sWebvisuhtm);
        AppLogger.info("Is file {0} exist: {1}", new Object[]{_sWebvisuhtm, _xWebvisuhtm});
        if (_xWebvisuhtm) {
            cleanFiles(_sWebvisuhtm);
            AppLogger.info("Delete: {0}", new Object[]{_sWebvisuhtm});
        }
        _xWebvisujar = checkFile(_sWebvisujar);
        AppLogger.info("Is file {0} exist: {1}", new Object[]{_sWebvisujar, _xWebvisujar});
        if (_xWebvisujar) {
            cleanFiles(_sWebvisujar);
            AppLogger.info("Delete: {0}", new Object[]{_sWebvisujar});
        }
        _xMinmljar = checkFile(_sMinmljar);
        AppLogger.info("Is file {0} exist: {1}", new Object[]{_sMinmljar, _xMinmljar});
        if (_xMinmljar) {
            cleanFiles(_sMinmljar);
            AppLogger.info("Delete: {0}", new Object[]{_sMinmljar});
        }
    }
}
