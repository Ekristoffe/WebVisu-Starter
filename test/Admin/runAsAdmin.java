package Admin;

import java.io.File;

public class runAsAdmin {
  
  public static void run(
          String jarPath,
          String pemPath,
          String alias) throws Exception {

      String os = System.getProperty("os.name")
              .toLowerCase(java.util.Locale.ROOT);

      String javaExe = System.getProperty("java.home")
              + File.separator + "bin"
              + File.separator + (os.contains("win") ? "javaw.exe" : "java");

      String mainClass = "WebVisuClass.AdminCertificateInstaller";

      if (os.contains("win")) {

          // Uses JNA ShellExecuteEx with the "runas" verb
          String arguments =
                  "-cp \"" + jarPath + "\" "
                  + mainClass + " "
                  + "\"" + pemPath + "\" "
                  + "\"" + alias + "\"";

          WindowsAdminLauncher.runAsAdmin(javaExe, arguments);

      } else if (os.contains("linux")) {

          Process process = new ProcessBuilder(
                  "pkexec",
                  javaExe,
                  "-cp",
                  jarPath,
                  mainClass,
                  pemPath,
                  alias
          ).start();

          int exitCode = process.waitFor();

          if (exitCode != 0) {
              throw new Exception(
                  "Certificate installation failed: " + exitCode
              );
          }

      } else {
          throw new UnsupportedOperationException(
                  "Unsupported OS: " + os
          );
      }
  }
}
