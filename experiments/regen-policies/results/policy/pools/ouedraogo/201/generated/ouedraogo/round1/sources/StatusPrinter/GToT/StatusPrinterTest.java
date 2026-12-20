package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusListener;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusPrinter}.
 *
 * <p>All public static methods of {@code StatusPrinter} are exercised with
 * typical usage, edge‑case inputs and expected exception scenarios.
 *
 * <p>Because the library does not expose concrete implementations of
 * {@link Context}, {@link StatusManager} and {@link Status}, tiny in‑package
 * test doubles are provided.  They implement only the members required for the
 * tests and behave like the real classes with respect to the contract used by
 * {@link StatusPrinter2}.
 */
public class StatusPrinterTest {

    /** Capture the output of the printer. */
    private ByteArrayOutputStream outContent;
    private PrintStream originalOut;

    @Before
    public void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        originalOut = System.out;
        // StatusPrinter uses its own PrintStream; we replace it via the API.
        StatusPrinter.setPrintStream(new PrintStream(outContent));
    }

    @After
    public void restoreStreams() {
        StatusPrinter.setPrintStream(originalOut);
    }

    /* --------------------------------------------------------------
     *  Helper test doubles
     * -------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used by the tests. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message) {
            this(level, message, System.currentTimeMillis(), null);
        }

        SimpleStatus(int level, String message, long timestamp, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return this; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return timestamp; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return !children.isEmpty(); }

        @Override public void add(Status child) { children.add(child); }

        @Override public boolean remove(Status child) { return children.remove(child); }

        @Override public Iterator<Status> iterator() { return children.iterator(); }

        // The constants defined in the real Status interface are not accessible
        // here, so we expose them as static fields for the test code.
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;
    }

    /** Minimal {@link StatusManager} implementation. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() { statusList.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simpleContext";

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objects.get(key); }

        @Override public void putObject(String key, Object value) { objects.put(key, value); }

        @Override public String getProperty(String key) { return properties.get(key); }

        @Override public void putProperty(String key, String value) { properties.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // default methods from PropertyContainer are inherited automatically.
    }

    /* --------------------------------------------------------------
     *  Tests for each public static method
     * -------------------------------------------------------------- */

    @Test
    public void testSetPrintStream_NullPrintStream() {
        try {
            StatusPrinter.setPrintStream(null);
            // According to the implementation of StatusPrinter2 a null argument
            // will cause a NullPointerException when later used. We only verify that
            // the call itself does not throw.
        } catch (NullPointerException npe) {
            fail("setPrintStream should accept null (delegates to StatusPrinter2); got NPE");
        }
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoErrorsOrWarnings() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO, "All good"));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        assertEquals("Output should be empty when there are no WARN/ERROR entries",
                "", outContent.toString().trim());
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithWarning() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.WARN, "A warning"));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String output = outContent.toString();
        assertTrue("Output must contain the warning message", output.contains("A warning"));
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithErrorAndThreshold() {
        SimpleContext ctx = new SimpleContext();
        long now = System.currentTimeMillis();
        SimpleStatus oldError = new SimpleStatus(SimpleStatus.ERROR, "Old error", now - 10_000, null);
        SimpleStatus recentError = new SimpleStatus(SimpleStatus.ERROR, "Recent error", now, null);
        ctx.getStatusManager().add(oldError);
        ctx.getStatusManager().add(recentError);

        // Threshold set to now - 5 seconds, so only the recent error should appear.
        long threshold = now - 5_000;
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, threshold);
        String output = outContent.toString();
        assertTrue("Output must contain recent error", output.contains("Recent error"));
        assertFalse("Output must NOT contain old error", output.contains("Old error"));
    }

    @Test
    public void testPrintIfErrorsOccured_NoError() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.WARN, "Just a warning"));
        StatusPrinter.printIfErrorsOccured(ctx);
        assertEquals("When there is no ERROR, nothing should be printed", "", outContent.toString().trim());
    }

    @Test
    public void testPrintIfErrorsOccured_WithError() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.ERROR, "Fatal problem"));
        StatusPrinter.printIfErrorsOccured(ctx);
        String output = outContent.toString();
        assertTrue("Output must contain the error message", output.contains("Fatal problem"));
    }

    @Test
    public void testPrint_Context_AllLevels() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO, "Info"));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.WARN, "Warn"));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.ERROR, "Error"));
        StatusPrinter.print(ctx);
        String output = outContent.toString();
        assertTrue(output.contains("Info"));
        assertTrue(output.contains("Warn"));
        assertTrue(output.contains("Error"));
    }

    @Test
    public void testPrint_Context_WithThreshold() {
        SimpleContext ctx = new SimpleContext();
        long now = System.currentTimeMillis();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO, "Old", now - 20_000, null));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO, "New", now, null));

        long threshold = now - 10_000;
        StatusPrinter.print(ctx, threshold);
        String output = outContent.toString();
        assertFalse(output.contains("Old"));
        assertTrue(output.contains("New"));
    }

    @Test
    public void testPrint_StatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(SimpleStatus.ERROR, "SM error"));
        StatusPrinter.print(sm);
        String output = outContent.toString();
        assertTrue(output.contains("SM error"));
    }

    @Test
    public void testPrint_StatusManager_WithThreshold() {
        SimpleStatusManager sm = new SimpleStatusManager();
        long now = System.currentTimeMillis();
        sm.add(new SimpleStatus(SimpleStatus.ERROR, "Old SM", now - 15_000, null));
        sm.add(new SimpleStatus(SimpleStatus.ERROR, "New SM", now, null));

        long threshold = now - 5_000;
        StatusPrinter.print(sm, threshold);
        String output = outContent.toString();
        assertFalse(output.contains("Old SM"));
        assertTrue(output.contains("New SM"));
    }

    @Test
    public void testPrint_List() {
        List<Status> list = new ArrayList<>();
        list.add(new SimpleStatus(SimpleStatus.WARN, "List warning"));
        StatusPrinter.print(list);
        String output = outContent.toString();
        assertTrue(output.contains("List warning"));
    }

    @Test
    public void testBuildStr() {
        StringBuilder sb = new StringBuilder();
        SimpleStatus status = new SimpleStatus(SimpleStatus.INFO, "BuildStr test");
        // Indentation of two spaces
        StatusPrinter.buildStr(sb, "  ", status);
        String result = sb.toString();
        // The exact format is defined by StatusPrinter2; we only verify that the
        // message and indentation appear in the resulting string.
        assertTrue(result.contains("BuildStr test"));
        assertTrue(result.startsWith("  "));
    }

    /* --------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NullContext() {
        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(null);
            fail("Expected NullPointerException when context is null");
        } catch (NullPointerException expected) {
            // Expected behaviour
        }
    }

    @Test
    public void testPrint_NullStatusManager() {
        Context ctx = new SimpleContext() {
            @Override public StatusManager getStatusManager() { return null; }
        };
        try {
            StatusPrinter.print(ctx);
            fail("Expected NullPointerException when StatusManager is null");
        } catch (NullPointerException expected) {
            // Expected
        }
    }

    @Test
    public void testPrint_NullList() {
        try {
            StatusPrinter.print((List<Status>) null);
            fail("Expected NullPointerException when status list is null");
        } catch (NullPointerException expected) {
            // Expected
        }
    }

    @Test
    public void testBuildStr_NullStringBuilder() {
        try {
            StatusPrinter.buildStr(null, "  ", new SimpleStatus(SimpleStatus.INFO, "msg"));
            fail("Expected NullPointerException when StringBuilder is null");
        } catch (NullPointerException expected) {
            // Expected
        }
    }

    @Test
    public void testBuildStr_NullStatus() {
        try {
            StatusPrinter.buildStr(new StringBuilder(), "  ", null);
            fail("Expected NullPointerException when Status is null");
        } catch (NullPointerException expected) {
            // Expected
        }
    }
}
