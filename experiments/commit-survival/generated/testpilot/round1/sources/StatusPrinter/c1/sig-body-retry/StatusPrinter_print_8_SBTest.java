package ch.qos.logback.core.util;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class StatusPrinter_print_8_SBTest {

    @Test
    public void testPrint() throws Exception {
        // Capture the output of StatusPrinter by redirecting System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testOut = new PrintStream(baos, true, StandardCharsets.UTF_8);
        System.setOut(testOut);

        try {
            // Prepare a StatusManager with a known status using LoggerContext
            LoggerContext loggerContext = new LoggerContext();
            StatusManager sm = loggerContext.getStatusManager();
            sm.add(new ErrorStatus("test error message", null));

            // Use a very large threshold so that the status is not filtered out
            StatusPrinter.print(sm, Long.MAX_VALUE);

            // Flush and read the captured output
            testOut.flush();
            String output = baos.toString(StandardCharsets.UTF_8.name());

            // Verify that the printed output contains the expected message and level
            assertTrue("Output should contain the error message", output.contains("test error message"));
            assertTrue("Output should contain the level indicator", output.contains("ERROR"));
        } finally {
            // Restore the original System.out to avoid side‑effects on other tests
            System.setOut(originalOut);
        }
    }
}
