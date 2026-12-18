import com.sun.jna.Native;
import com.sun.jna.Platform;

public class testJNA {
    public static void main(String[] args) {

        System.out.println("JNA version: " + Native.VERSION);

        System.out.println("JNA version: "
                + Native.VERSION);

        System.out.println("Operating system: "
                + System.getProperty("os.name"));

        System.out.println("Is Windows: "
                + Platform.isWindows());

        System.out.println("Is Linux: "
                + Platform.isLinux());
    }
}
