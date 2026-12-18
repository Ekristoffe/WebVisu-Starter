package Admin;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import WebVisuClass.AppLogger;

public class AdminLauncher {

    public static final int EXIT_SUCCESS = 0;
    public static final int EXIT_FAILED = -1;

    public static int installCertificate(
            String pemFilePath,
            String alias) {

        try {
            String javaHome = System.getProperty("java.home");

            boolean windows = System.getProperty("os.name")
                    .toLowerCase(Locale.ROOT)
                    .contains("win");

            String javaExe = javaHome + File.separator + "bin"
                    + File.separator + (windows ? "javaw.exe" : "java");

            File jarFile = new File(
                    AdminLauncher.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI());

            String mainClass = AdminCertificateInstaller.class.getName();

            List<String> command = new ArrayList<>();

            if (windows) {

                // PowerShell command with UAC cancellation handling
                String psCommand =
                    "try { " +
                    "    $p = Start-Process -FilePath " + psQuote(javaExe) +
                    "        -ArgumentList @(" +
                                psQuote("-cp") + "," +
                                psQuote("\"" + jarFile.getAbsolutePath() + "\"") + "," +
                                psQuote(mainClass) + "," +
                                psQuote("\"" + pemFilePath + "\"") + "," +
                                psQuote("\"" + alias + "\"") +
                    "        ) -Verb RunAs -Wait -PassThru -ErrorAction Stop; " +
                    "    exit $p.ExitCode; " +
                    "} catch { " +
                    //"    if ($_.Exception.HResult -eq -2147023673) { " +
                    //"        exit 1223; " +
                    //"    } " +
                    /*
                    "    $ex = $_.Exception; " +
                    "    while ($null -ne $ex) { " +
                    "        $hr = $ex.HResult; " +
                    "        $native = 0; " +
                    "        if ($ex -is [System.ComponentModel.Win32Exception]) { " +
                    "            $native = $ex.NativeErrorCode; " +
                    "        } " +
                    "        if ($native -eq 1223 -or " +
                    "            ($hr -band 0xFFFF) -eq 1223) { " +
                    "            exit 1223; " +
                    "        } " +
                    "        $ex = $ex.InnerException; " +
                    "    } " +
                    "    exit 1; " + 
                    */
                    /*
                    "    $ex = $_.Exception; " +
                    "    while ($null -ne $ex) { " +
                    "        if ($ex -is [System.ComponentModel.Win32Exception]) { " +
                    "            exit $ex.NativeErrorCode; " +
                    "        } " +
                    "        $ex = $ex.InnerException; " +
                    "    } " +
                    */
                    "    exit 1; " +
                    "}";

                command.add("powershell.exe");
                command.add("-NoProfile");
                command.add("-NonInteractive");
                command.add("-Command");
                command.add(psCommand);

            } else {

                // Linux: use PolicyKit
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

            int exitCode = process.waitFor();

            if (exitCode == EXIT_SUCCESS) {
                AppLogger.info("Certificate installed successfully");
            } else {
                AppLogger.warning("Certificate installation failed");
            }

            return exitCode;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            AppLogger.warning(
                "Certificate installation interrupted"
            );

            return EXIT_FAILED;

        } catch (IOException | URISyntaxException e) {

            AppLogger.severe(
                "Cannot install certificate: {0}",
                e.toString()
            );

            return EXIT_FAILED;
        }
    }

    private static String psQuote(String value) {
        return "'" + value.replace("'", "''") + "'";
    }
}