package Admin;

public class installCertificateAsAdmin {

public static void installCertificateAsAdmin(
        String jarPath,
        String pemPath,
        String alias) throws Exception {

    String os = System.getProperty("os.name")
            .toLowerCase(java.util.Locale.ROOT);

    if (os.contains("win")) {

        String javaExe = System.getProperty("java.home")
                + "\\bin\\javaw.exe";

        String arguments =
                "-cp \"" + jarPath + "\" "
                + "WebVisuClass.AdminCertificateInstaller "
                + "\"" + pemPath + "\" "
                + "\"" + alias + "\"";

        WindowsAdminLauncher.runAsAdmin(javaExe, arguments);

    } else if (os.contains("linux")) {

        int result = runAsAdminLinux(jarPath, pemPath, alias);

        if (result != 0) {
            throw new Exception(
                "Certificate installation failed: " + result
            );
        }

    } else {
        throw new UnsupportedOperationException(
                "Unsupported OS: " + os
        );
    }
}

}
