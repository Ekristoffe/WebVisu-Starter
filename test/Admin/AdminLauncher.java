package Admin;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import WebVisuClass.AppLogger;

public class AdminLauncher {

    public static int installCertificate(
            String pemFilePath,
            String alias) throws IOException, InterruptedException,
                                  URISyntaxException {

        String javaHome = System.getProperty("java.home");

        boolean windows = System.getProperty("os.name")
                .toLowerCase(java.util.Locale.ROOT)
                .contains("win");

        String javaExe = javaHome + File.separator + "bin"
                + File.separator + (windows ? "javaw.exe" : "java");

        File jarFile = new File(
                AdminLauncher.class.getProtectionDomain()
                        .getCodeSource().getLocation().toURI());

        String mainClass = AdminCertificateInstaller.class.getName();

        List<String> command = new ArrayList<>();

        try{
            if (windows) {

                String psCommand =
                    "$p = Start-Process -FilePath " + psQuote(javaExe) +
                    " -ArgumentList @(" +
                    psQuote("-cp") + "," +
                    psQuote("\"" + jarFile.getAbsolutePath() + "\"") + "," +
                    psQuote(mainClass) + "," +
                    psQuote("\"" + pemFilePath + "\"") + "," +
                    psQuote("\"" + alias + "\"") +
                    ") -Verb RunAs -Wait -PassThru; exit $p.ExitCode";

                command.add("powershell.exe");
                command.add("-NoProfile");
                command.add("-Command");
                command.add(psCommand);

            } else {

                command.add("pkexec");
                command.add(javaExe);
                command.add("-cp");
                command.add(jarFile.getAbsolutePath());
                command.add(mainClass);
                command.add(pemFilePath);
                command.add(alias);
            }

            Process process = new ProcessBuilder(command)
                    .inheritIO()
                    .start();

            return process.waitFor();
        } catch (Exception eex) {
            AppLogger.severe("Cannot install certificate: {0}", eex.toString());
            return -1;
        }
    }

    private static String psQuote(String value) {
        return "'" + value.replace("'", "''") + "'";
    }
}