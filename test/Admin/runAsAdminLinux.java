package Admin;

public class runAsAdminLinux {

  public static int runAsAdminLinux(
        String jarPath,
        String pemPath,
        String alias) throws Exception {

    String javaExe = System.getProperty("java.home")
            + "/bin/java";

    Process process = new ProcessBuilder(
            "pkexec",
            javaExe,
            "-cp",
            jarPath,
            "WebVisuClass.AdminCertificateInstaller",
            pemPath,
            alias
    ).start();

    return process.waitFor();
}

}
