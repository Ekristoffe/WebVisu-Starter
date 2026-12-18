package Admin;
import com.sun.jna.platform.linux.*;

import com.sun.jna.platform.win32.Shell32;
import com.sun.jna.platform.win32.ShellAPI;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT;

public class WindowsAdminLauncher {

    public static void runAsAdmin(String javaExe, String arguments)
            throws Exception {

        ShellAPI.SHELLEXECUTEINFO info =
                new ShellAPI.SHELLEXECUTEINFO();

        info.lpVerb = "runas";
        info.lpFile = javaExe;
        info.lpParameters = arguments;
        info.nShow = 1;

        info.fMask = ShellAPI.SEE_MASK_NOCLOSEPROCESS;

        if (!Shell32.INSTANCE.ShellExecuteEx(info)) {
            throw new Exception(
                "Cannot start administrator process. Windows error: "
                + Kernel32.INSTANCE.GetLastError()
            );
        }

        // Wait until elevated process finishes
        try {
            Kernel32.INSTANCE.WaitForSingleObject(
                info.hProcess,
                WinBase.INFINITE
            );

            com.sun.jna.ptr.IntByReference exitCode =
                new com.sun.jna.ptr.IntByReference();

            if (!Kernel32.INSTANCE.GetExitCodeProcess(
                    info.hProcess, exitCode)) {
                throw new Exception("Cannot retrieve process exit code");
            }

            if (exitCode.getValue() != 0) {
                throw new Exception(
                    "Administrator process failed: "
                    + exitCode.getValue()
                );
            }

        } finally {
            Kernel32.INSTANCE.CloseHandle(info.hProcess);
        }
    }
}