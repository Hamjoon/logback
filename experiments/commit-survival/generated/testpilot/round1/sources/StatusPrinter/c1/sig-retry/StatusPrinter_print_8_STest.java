package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link StatusPrinter#print(StatusManager, long)}.
 */
public class StatusPrinter_print_8_STest {

    /**
     * A very small {@link StatusManager} implementation that stores the added
     * {@link Status} objects in a list.  It implements only the methods required
     * by {@link StatusPrinter} and provides no‑op implementations for the rest.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public void add(Status status, int i) {
            statusList.add(status);
        }

        @Override
        public void add(Status status, Throwable t) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        // ----- No‑op implementations for the remaining StatusManager methods -----
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addInfo(String msg, Object... args) {}
        @Override public void addInfo(String msg, Object... args) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addError(String msg, Object... args) {}
    }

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
            SimpleStatusManager sm = new SimpleStatusManager();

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
