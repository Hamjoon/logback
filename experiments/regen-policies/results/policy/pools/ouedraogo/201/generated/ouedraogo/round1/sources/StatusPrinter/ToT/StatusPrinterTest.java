package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusPrinter}.
 *
 * <p>The tests use tiny concrete implementations of {@link Context},
 * {@link StatusManager} and {@link Status} that are defined as private static
 * classes inside the test file.  This satisfies the requirement to avoid
 * mocking frameworks while still providing real objects that the
 * {@link StatusPrinter2} singleton can work with.</p>
 *
 * <p>Each public static method of {@code StatusPrinter} is exercised at least
 * once, covering typical usage, edge‑cases (e.g. threshold filtering) and
 * verifying that the configured {@link PrintStream} receives the expected
 * output.</p>
 */
public class StatusPrinterTest {

    /** Capture everything that StatusPrinter writes. */
    private ByteArrayOutputStream baos;
    private PrintStream originalOut;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        PrintStream capture = new PrintStream(baos, true);
        originalOut = System.out;
        // StatusPrinter delegates to its singleton StatusPrinter2, which
        // uses a PrintStream that can be set via setPrintStream.
        StatusPrinter.setPrintStream(capture);
    }

    @After
    public void tearDown() {
        // Restore the original System.out (not strictly required for the
        // static singleton but good practice for test isolation).
        System.setOut(originalOut);
    }

    /**
     * Helper to create a {@link SimpleContext} with a single {@link SimpleStatus}
     * of the given level, message and timestamp.
     */
    private SimpleContext makeContext(int level, String message, long timestamp) {
        SimpleStatus status = new SimpleStatus(level, message, timestamp);
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(status);
        SimpleContext ctx = new SimpleContext(sm);
        ctx.setName("test-context");
        return ctx;
    }

    /**
     * Verify that {@code setPrintStream} really redirects the output of the
     * printer.
     */
    @Test
    public void testSetPrintStream_andPrint() {
        SimpleContext ctx = makeContext(SimpleStatus.INFO, "info msg", System.currentTimeMillis());
        // The generic print method should always emit something (the context name
        // and at least one status line).
        StatusPrinter.print(ctx);
        String out = baos.toString();
        assertTrue("Output should contain the context name", out.contains("test-context"));
        assertTrue("Output should contain the status message", out.contains("info msg"));
    }

    /**
     * {@code printInCaseOfErrorsOrWarnings} must emit output when a WARN status
     * is present.
     */
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_withWarning() {
        SimpleContext ctx = makeContext(SimpleStatus.WARN, "warning issued", System.currentTimeMillis());
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = baos.toString();
        assertTrue("WARN message should be printed", out.contains("warning issued"));
        // INFO level should be ignored – ensure that only WARN/ERROR appear.
        assertFalse("INFO messages must not appear", out.contains("INFO"));
    }

    /**
     * {@code printIfErrorsOccured} must emit output only when an ERROR status
     * exists.
     */
    @Test
    public void testPrintIfErrorsOccured_withError() {
        SimpleContext ctx = makeContext(SimpleStatus.ERROR, "fatal error", System.currentTimeMillis());
        StatusPrinter.printIfErrorsOccured(ctx);
        String out = baos.toString();
        assertTrue("ERROR message should be printed", out.contains("fatal error"));
    }

    /**
     * Verify that the threshold parameter filters out older events.
     * The test creates two statuses: one older than the threshold and one newer.
     * Only the newer status should be printed.
     */
    @Test
    public void testPrintWithThreshold_filtersOldStatuses() {
        long now = System.currentTimeMillis();

        // older status (timestamp = now - 10_000)
        SimpleStatus old = new SimpleStatus(SimpleStatus.WARN, "old warning", now - 10_000);
        // newer status (timestamp = now)
        SimpleStatus fresh = new SimpleStatus(SimpleStatus.ERROR, "fresh error", now);

        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(old);
        sm.add(fresh);
        SimpleContext ctx = new SimpleContext(sm);
        ctx.setName("threshold-context");

        // threshold = now - 5_000 → only 'fresh' should survive
        StatusPrinter.print(ctx, now - 5_000);
        String out = baos.toString();

        assertFalse("Old status must be filtered out", out.contains("old warning"));
        assertTrue("Fresh status must be printed", out.contains("fresh error"));
    }

    /**
     * Directly test the overload that prints a {@link StatusManager}.
     */
    @Test
    public void testPrintStatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(SimpleStatus.INFO, "manager info", System.currentTimeMillis()));
        StatusPrinter.print(sm);
        String out = baos.toString();
        assertTrue("StatusManager output should contain the status message", out.contains("manager info"));
    }

    /**
     * Directly test the overload that prints a {@link List<Status>}.
     */
    @Test
    public void testPrintStatusList() {
        List<Status> list = new ArrayList<>();
        list.add(new SimpleStatus(SimpleStatus.WARN, "list warning", System.currentTimeMillis()));
        StatusPrinter.print(list);
        String out = baos.toString();
        assertTrue("List output should contain the warning message", out.contains("list warning"));
    }

    /**
     * Verify that the static helper {@code buildStr} forwards to the singleton
     * and produces a correctly formatted line.
     */
    @Test
    public void testBuildStr() {
        StringBuilder sb = new StringBuilder();
        SimpleStatus s = new SimpleStatus(SimpleStatus.ERROR, "buildStr test", System.currentTimeMillis());
        // Use a simple indentation string.
        StatusPrinter.buildStr(sb, "  ", s);
        String result = sb.toString();
        // The exact format is defined by StatusPrinter2; we only assert that the
        // message and the indentation appear.
        assertTrue("Result should contain indentation", result.startsWith("  "));
        assertTrue("Result should contain the status message", result.contains("buildStr test"));
    }

    /* -----------------------------------------------------------------------
     * Minimal concrete implementations of the library interfaces.
     * --------------------------------------------------------------------- */

    /** Very small {@link Status} implementation sufficient for the tests. */
    private static class SimpleStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

        private final int level;
        private final String message;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message, long timestamp) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return null; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return !children.isEmpty(); }

        @Override public void add(Status child) { children.add(child); }

        @Override public boolean remove(Status child) { return children.remove(child); }

        @Override public Iterator<Status> iterator() { return children.iterator(); }
    }

    /** Very small {@link StatusManager} implementation. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) {}

        @Override public void clear() { statusList.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Very small {@link Context} implementation. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private String name;
        private long birthTime = System.currentTimeMillis();

        SimpleContext() { }

        SimpleContext(StatusManager sm) {
            // Allow injection of a pre‑populated manager (used by the tests).
            if (sm instanceof SimpleStatusManager) {
                this.statusManager.statusList.addAll(sm.getCopyOfStatusList());
            }
        }

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objects.get(key); }

        @Override public void putObject(String key, Object value) { objects.put(key, value); }

        @Override public String getProperty(String key) { return properties.get(key); }

        @Override public void putProperty(String key, String value) { properties.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return birthTime; }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public void register(LifeCycle component) {}

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }
}
