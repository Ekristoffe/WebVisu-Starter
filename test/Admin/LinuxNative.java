package Admin;

import com.sun.jna.Library;
import com.sun.jna.Native;

public class LinuxNative {

    public interface CLibrary extends Library {

        CLibrary INSTANCE =
            Native.load("c", CLibrary.class);

        int geteuid();
    }

    public static boolean isRoot() {
        return CLibrary.INSTANCE.geteuid() == 0;
    }
}