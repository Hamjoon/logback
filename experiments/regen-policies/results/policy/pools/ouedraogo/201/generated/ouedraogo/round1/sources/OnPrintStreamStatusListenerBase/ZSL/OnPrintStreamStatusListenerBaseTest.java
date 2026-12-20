package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.StatusPrinter;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream printStream;

        TestListener(PrintStream ps) {
            this.printStream = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    private ByteArrayOutputStream baos;
    private PrintStream ps;
    private TestListener listener;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        ps = new PrintStream(baos, true);
        listener = new TestListener(ps);
    }

    @Test
    public void testAddStatusEventWhenNotStartedDoesNotPrint() {
        InfoStatus status = new InfoStatus("not started", this);
        listener.addStatusEvent(status);
        assertEquals("No output expected when listener is not started", "", baos.toString());
    }

    @Test
    public void testAddStatusEventWhenStartedPrintsMessage() {
        listener.start(); // marks as started
        InfoStatus status = new InfoStatus("hello world", this);
        listener.addStatusEvent(status);
        String output = baos.toString();
        // The output should contain the message supplied to the status
        assertTrue("Output should contain the status message", output.contains("hello world"));
    }

    @Test
    public void testPrefixIsAppliedToPrintedMessage() {
        listener.setPrefix("PREFIX-");
        listener.start();
        InfoStatus status = new InfoStatus("msg-with-prefix", this);
        listener.addStatusEvent(status);
        String output = baos.toString();
        assertTrue("Output should start with the configured prefix", output.startsWith("PREFIX-"));
    }

    @Test
    public void testSetAndGetRetrospectiveThreshold() {
        long newThreshold = 1234L;
        listener.setRetrospective(newThreshold);
        assertEquals("Retrospective threshold should be updated", newThreshold, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        assertFalse("Default resetResistant should be false", listener.isResetResistant());
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setter", listener.isResetResistant());
    }

    @Test
    public void testStartStopIsStartedFlag() {
        assertFalse("Initially not started", listener.isStarted());
        listener.start();
        assertTrue("After start() should be started", listener.isStarted());
        listener.stop();
        assertFalse("After stop() should not be started", listener.isStarted());
    }

    @Test
    public void testRetrospectivePrintWithRecentStatus() {
        // Prepare a real Context with a StatusManager
        ContextBase context = new ContextBase();
        listener.setContext(context);

        // Add a fresh status to the manager (timestamp = now)
        InfoStatus recentStatus = new InfoStatus("recent status", this);
        context.getStatusManager().add(recentStatus);

        // Ensure the retrospective threshold is large enough to include the recent status
        listener.setRetrospective(1000L); // 1 second
        listener.start(); // start triggers retrospectivePrint

        String output = baos.toString();
        assertTrue("Retrospective print should have output the recent status",
                output.contains("recent status"));
    }

    @Test
    public void testRetrospectivePrintSkippedWhenThresholdZero() {
        ContextBase context = new ContextBase();
        listener.setContext(context);
        InfoStatus status = new InfoStatus("should not appear", this);
        context.getStatusManager().add(status);

        listener.setRetrospective(0L); // disabling retrospective printing
        listener.start();

        String output = baos.toString();
        // No output expected because retrospectivePrint is bypassed
        assertEquals("No output when retrospective threshold is zero", "", output);
    }

    @Test
    public void testIsElapsedTimeLongerThanThresholdLogicViaReflection() throws Exception {
        // Use reflection to access the private method isElapsedTimeLongerThanThreshold
        java.lang.reflect.Method method = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        method.setAccessible(true);

        // Case 1: elapsed time smaller than threshold -> should return true
        long now = System.currentTimeMillis();
        long timestamp = now - 100; // elapsed = 100
        listener.setRetrospective(200L); // threshold = 200
        boolean result = (boolean) method.invoke(listener, now, timestamp);
        assertTrue("Elapsed time 100 < threshold 200 should return true", result);

        // Case 2: elapsed time larger than threshold -> should return false
        timestamp = now - 300; // elapsed = 300
        result = (boolean) method.invoke(listener, now, timestamp);
        assertFalse("Elapsed time 300 > threshold 200 should return false", result);
    }
}
