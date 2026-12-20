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
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class StatusPrinterTest {

    /*** ----------------------------------------------------------------------
     *  Minimal concrete implementations of the library’s interfaces.
     *  ------------------------------------------------------------------- ***/

    /** Simple {@link Status} implementation used by the tests. */
    private static class SimpleStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

        private final int level;
        private final String message;
        private final long timestamp;
        private final Object origin;
        private final Throwable throwable;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message) {
            this(level, message, System.currentTimeMillis(), null, null);
        }

        SimpleStatus(int level, String message, long timestamp,
                     Object origin, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.origin = origin;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return !children.isEmpty(); }

        @Override public void add(Status child) { children.add(child); }

        @Override public boolean remove(Status child) { return children.remove(child); }

        @Override public Iterator<Status> iterator() { return children.iterator(); }
    }

    /** Simple {@link StatusManager} implementation used by the tests. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return true; }

        @Override public void remove(StatusListener listener) { /* no‑op */ }

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Simple {@link Context} implementation used by the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "test-context";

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

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /*** ----------------------------------------------------------------------
     *  Helper to capture printed output.
     *  ------------------------------------------------------------------- ***/
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream testPrintStream = new PrintStream(outContent);

    @After
    public void resetPrintStream() {
        // Restore the default System.out after each test.
        StatusPrinter.setPrintStream(System.out);
        outContent.reset();
    }

    /*** ----------------------------------------------------------------------
     *  Test: setPrintStream + generic print(Context)
     *  ------------------------------------------------------------------- ***/
    @Test
    public void testSetPrintStreamAndPrintAll() {
        StatusPrinter.setPrintStream(testPrintStream);

        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO, "info message"));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.WARN, "warn message"));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.ERROR, "error message"));

        // print should output *all* statuses irrespective of level.
        StatusPrinter.print(ctx);

        String output = outContent.toString();
        assertTrue("Output should contain INFO message", output.contains("info message"));
        assertTrue("Output should contain WARN message", output.contains("warn message"));
        assertTrue("Output should contain ERROR message", output.contains("error message"));
    }

    /*** ----------------------------------------------------------------------
     *  Test: printInCaseOfErrorsOrWarnings prints when WARN/ERROR present.
     *  ------------------------------------------------------------------- ***/
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithWarning() {
        StatusPrinter.setPrintStream(testPrintStream);
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.WARN, "warning only"));

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);

        String output = outContent.toString();
        assertTrue("Output must contain the warning", output.contains("warning only"));
    }

    /*** ----------------------------------------------------------------------
     *  Test: printInCaseOfErrorsOrWarnings prints nothing when only INFO.
     *  ------------------------------------------------------------------- ***/
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoWarningsOrErrors() {
        StatusPrinter.setPrintStream(testPrintStream);
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO, "pure info"));

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);

        String output = outContent.toString();
        assertEquals("No output expected for pure INFO statuses", "", output.trim());
    }

    /*** ----------------------------------------------------------------------
     *  Test: threshold filtering – older events are omitted.
     *  ------------------------------------------------------------------- ***/
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithThreshold() throws InterruptedException {
        StatusPrinter.setPrintStream(testPrintStream);
        SimpleContext ctx = new SimpleContext();

        long past = System.currentTimeMillis() - 10_000; // 10 seconds ago
        long now  = System.currentTimeMillis();

        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.ERROR, "old error", past, null, null));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.ERROR, "new error", now,   null, null));

        // Threshold set to "now - 5 seconds" → only the newer error should survive.
        long threshold = System.currentTimeMillis() - 5_000;
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, threshold);

        String output = outContent.toString();
        assertFalse("Old error must be filtered out", output.contains("old error"));
        assertTrue ("New error must appear", output.contains("new error"));
    }

    /*** ----------------------------------------------------------------------
     *  Test: printIfErrorsOccured prints only errors.
     *  ------------------------------------------------------------------- ***/
    @Test
    public void testPrintIfErrorsOccured() {
        StatusPrinter.setPrintStream(testPrintStream);
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.WARN,  "a warning"));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.ERROR, "an error"));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO,  "some info"));

        StatusPrinter.printIfErrorsOccured(ctx);

        String output = outContent.toString();
        assertTrue("Error must be printed", output.contains("an error"));
        assertFalse("Warning must NOT be printed", output.contains("a warning"));
        assertFalse("Info must NOT be printed", output.contains("some info"));
    }

    /*** ----------------------------------------------------------------------
     *  Test: print(StatusManager) and print(List<Status>) delegate correctly.
     *  ------------------------------------------------------------------- ***/
    @Test
    public void testPrintStatusManagerAndList() {
        StatusPrinter.setPrintStream(testPrintStream);
        SimpleContext ctx = new SimpleContext();
        SimpleStatus s1 = new SimpleStatus(SimpleStatus.WARN, "warn 1");
        SimpleStatus s2 = new SimpleStatus(SimpleStatus.ERROR, "error 1");
        ctx.getStatusManager().add(s1);
        ctx.getStatusManager().add(s2);

        // Print via StatusManager
        StatusPrinter.print(ctx.getStatusManager());

        // Print via explicit List
        StatusPrinter.print(ctx.getStatusManager().getCopyOfStatusList());

        String output = outContent.toString();
        // Both messages must appear twice (once per call)
        assertEquals("Each message should appear exactly twice",
                2, countOccurrences(output, "warn 1"));
        assertEquals("Each message should appear exactly twice",
                2, countOccurrences(output, "error 1"));
    }

    /*** ----------------------------------------------------------------------
     *  Test: buildStr produces a non‑empty string containing the message.
     *  ------------------------------------------------------------------- ***/
    @Test
    public void testBuildStrContainsMessage() {
        SimpleStatus status = new SimpleStatus(SimpleStatus.ERROR, "critical failure");
        StringBuilder sb = new StringBuilder();
        StatusPrinter.buildStr(sb, ">>> ", status);
        String result = sb.toString();

        assertFalse("Resulting string must not be empty", result.trim().isEmpty());
        assertTrue("Result must contain the original message", result.contains("critical failure"));
        assertTrue("Result must contain the indentation", result.contains(">>> "));
    }

    /*** ----------------------------------------------------------------------
     *  Helper: count how many times a substring occurs within a string.
     *  ------------------------------------------------------------------- ***/
    private int countOccurrences(String source, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = source.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }
}
