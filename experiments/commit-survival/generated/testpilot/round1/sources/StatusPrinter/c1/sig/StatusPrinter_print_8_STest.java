package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.BasicStatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Test for {@link StatusPrinter#print(StatusManager, long)}.
 */
public class StatusPrinter_print_8_STest {

    @Test
    public void testPrint() {
        // Preserve the original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream captureOut = new PrintStream(baos);
        System.setOut(captureOut);

        try {
            // -----------------------------------------------------------------
            // 1. Prepare a StatusManager with two different statuses
            // -----------------------------------------------------------------
            BasicStatusManager sm = new BasicStatusManager();

            // an error status
            ErrorStatus errorStatus = new ErrorStatus("error occurred", this);
            sm.add(errorStatus);

            // an info status
            InfoStatus infoStatus = new InfoStatus("info message", this);
            sm.add(infoStatus);

            // -----------------------------------------------------------------
            // 2. Print *all* statuses (threshold = 0) and verify the output
            // -----------------------------------------------------------------
            StatusPrinter.print(sm, 0L);
            captureOut.flush();
            String allOutput = baos.toString();

            assertTrue("Output should contain the error message",
                    allOutput.contains("error occurred"));
            assertTrue("Output should contain the info message",
                    allOutput.contains("info message"));

            // -----------------------------------------------------------------
            // 3. Print with a future timestamp threshold – no status should be printed
            // -----------------------------------------------------------------
            baos.reset(); // clear previous content
            long futureThreshold = System.currentTimeMillis() + 10_000L; // 10 seconds ahead
            StatusPrinter.print(sm, futureThreshold);
            captureOut.flush();
            String futureOutput = baos.toString();

            // The messages we added must not appear in the output for the future threshold
            assertFalse("Output should NOT contain the error message for future threshold",
                    futureOutput.contains("error occurred"));
            assertFalse("Output should NOT contain the info message for future threshold",
                    futureOutput.contains("info message"));
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
