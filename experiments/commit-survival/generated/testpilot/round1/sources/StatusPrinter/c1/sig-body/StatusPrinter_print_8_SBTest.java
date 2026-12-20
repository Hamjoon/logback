package ch.qos.logback.core.util;

import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class StatusPrinter_print_8_SBTest {

    @Test
    public void testPrint() {
        // Capture the output of StatusPrinter
        PrintStream originalPs = StatusPrinter.getPrintStream(); // remember original
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testPs = new PrintStream(baos, true, StandardCharsets.UTF_8);
        StatusPrinter.setPrintStream(testPs);

        try {
            // Prepare a StatusManager with a known status
            StatusManager sm = new BasicStatusManager();
            sm.add(new ErrorStatus("test error message", null));

            // Use a very large threshold so that the status is not filtered out
            StatusPrinter.print(sm, Long.MAX_VALUE);

            // Flush and read the captured output
            testPs.flush();
            String output = baos.toString(StandardCharsets.UTF_8.name());

            // Verify that the printed output contains the expected message and level
            assertTrue("Output should contain the error message", output.contains("test error message"));
            assertTrue("Output should contain the level indicator", output.contains("ERROR"));
        } finally {
            // Restore the original PrintStream to avoid side‑effects on other tests
            StatusPrinter.setPrintStream(originalPs);
        }
    }
}
