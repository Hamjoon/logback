package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import org.junit.Before;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    private static final String TEST_MESSAGE = "test-message";

    private ByteArrayOutputStream baos;
    private PrintStream ps;

    private OnPrintStreamStatusListenerBase listener;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        ps = new PrintStream(baos, true);
        listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                return ps;
            }
        };
    }

    /** Simple concrete implementation of the Status interface used only for testing. */
    private static class DummyStatus implements Status {

        private final long timestamp;
        private final String message;

        DummyStatus(long timestamp, String message) {
            this.timestamp = timestamp;
            this.message = message;
        }

        @Override public int INFO = 0;
        @Override public int WARN = 1;
        @Override public int ERROR = 2;

        @Override public int getLevel() { return INFO; }

        @Override public int getEffectiveLevel() { return INFO; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return null; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    @Test
    public void testPrefixGetterSetter() {
        assertNull(listener.getPrefix());
        listener.setPrefix("PREFIX-");
        assertEquals("PREFIX-", listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE,
                listener.getRetrospective());

        listener.setRetrospective(1234L);
        assertEquals(1234L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantGetterSetter() {
        assertFalse(listener.isResetResistant());
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());
    }

    @Test
    public void testStartStopBehaviour() {
        assertFalse(listener.isStarted());
        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse(listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenNotStartedDoesNotPrint() {
        DummyStatus status = new DummyStatus(System.currentTimeMillis(), TEST_MESSAGE);
        listener.addStatusEvent(status);
        assertEquals("", baos.toString());
    }

    @Test
    public void testAddStatusEventWhenStartedPrintsMessage() {
        listener.start();
        DummyStatus status = new DummyStatus(System.currentTimeMillis(), TEST_MESSAGE);
        listener.addStatusEvent(status);
        String output = baos.toString();
        assertTrue("Output should contain the original message", output.contains(TEST_MESSAGE));
    }

    @Test
    public void testAddStatusEventWithPrefix() {
        listener.setPrefix("[PREFIX] ");
        listener.start();
        DummyStatus status = new DummyStatus(System.currentTimeMillis(), TEST_MESSAGE);
        listener.addStatusEvent(status);
        String output = baos.toString();
        assertTrue("Output should start with the prefix", output.startsWith("[PREFIX] "));
        assertTrue("Output should contain the original message", output.contains(TEST_MESSAGE));
    }

    @Test
    public void testIsElapsedTimeLongerThanThreshold_TrueWhenWithinThreshold() throws Exception {
        // Set a small retrospective threshold (e.g., 500 ms)
        listener.setRetrospective(500L);
        // Use reflection to obtain the private method
        Method method = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        method.setAccessible(true);

        long now = System.currentTimeMillis();
        long recentTimestamp = now - 100; // 100 ms ago, within 500 ms threshold

        boolean result = (Boolean) method.invoke(listener, now, recentTimestamp);
        assertTrue("Timestamp within threshold should return true", result);
    }

    @Test
    public void testIsElapsedTimeLongerThanThreshold_FalseWhenBeyondThreshold() throws Exception {
        listener.setRetrospective(200L);
        Method method = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        method.setAccessible(true);

        long now = System.currentTimeMillis();
        long oldTimestamp = now - 500; // 500 ms ago, beyond 200 ms threshold

        boolean result = (Boolean) method.invoke(listener, now, oldTimestamp);
        assertFalse("Timestamp beyond threshold should return false", result);
    }

    @Test
    public void testStartDoesNotTriggerRetrospectivePrintWhenThresholdZero() {
        // Set retrospective to 0 so retrospectivePrint should be skipped
        listener.setRetrospective(0L);
        listener.start();
        // No status manager was set, therefore nothing should be printed
        assertEquals("", baos.toString());
    }

    @Test
    public void testStartTriggersRetrospectivePrintWhenThresholdPositive() {
        // Prepare a dummy status whose timestamp is recent enough to be printed
        long now = System.currentTimeMillis();
        DummyStatus recentStatus = new DummyStatus(now - 10, "recent");
        DummyStatus oldStatus = new DummyStatus(now - 1000, "old");

        // Minimal stub Context and StatusManager
        class SimpleStatusManager implements StatusManager {
            private final List<Status> list;
            SimpleStatusManager(List<Status> list) { this.list = list; }
            public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
            // The remaining methods of the real interface are not needed for this test
        }

        class SimpleContext implements Context {
            private final StatusManager sm;
            SimpleContext(StatusManager sm) { this.sm = sm; }
            @Override public StatusManager getStatusManager() { return sm; }
            // Other Context methods are irrelevant for this test and can be left unimplemented
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
        }

        List<Status> statusList = new ArrayList<>();
        statusList.add(recentStatus);
        statusList.add(oldStatus);
        SimpleStatusManager sm = new SimpleStatusManager(statusList);
        SimpleContext ctx = new SimpleContext(sm);

        // Attach the context to the listener (inherited from ContextAwareBase)
        listener.setContext(ctx);
        // Use a small retrospective threshold so that only the recent status is printed
        listener.setRetrospective(100L);
        listener.start();

        String output = baos.toString();
        assertTrue("Output should contain the recent status message", output.contains("recent"));
        assertFalse("Output should NOT contain the old status message", output.contains("old"));
    }
}
