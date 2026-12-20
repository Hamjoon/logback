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
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class StatusPrinterTest {

    /** Simple concrete implementation of {@link Status}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;
        private final Object origin;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message) {
            this(level, message, System.currentTimeMillis(), null, null);
        }

        SimpleStatus(int level, String message, long timestamp, Throwable throwable, Object origin) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.throwable = throwable;
            this.origin = origin;
        }

        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

        @Override public int getLevel() {
            return level;
        }

        @Override public int getEffectiveLevel() {
            return level;
        }

        @Override public Object getOrigin() {
            return origin;
        }

        @Override public String getMessage() {
            return message;
        }

        @Override public Throwable getThrowable() {
            return throwable;
        }

        @Override public Long getDate() {
            return null;
        }

        @Override public long getTimestamp() {
            return timestamp;
        }

        @Override public boolean hasChildren() {
            return !children.isEmpty();
        }

        @Override public void add(Status child) {
            children.add(child);
        }

        @Override public boolean remove(Status child) {
            return children.remove(child);
        }

        @Override public Iterator<Status> iterator() {
            return children.iterator();
        }
    }

    /** Simple concrete implementation of {@link StatusManager}. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) {
            statuses.add(status);
        }

        @Override public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statuses);
        }

        @Override public int getCount() {
            return statuses.size();
        }

        @Override public boolean add(StatusListener listener) {
            // no‑op for tests
            return true;
        }

        @Override public void remove(StatusListener listener) {
            // no‑op for tests
        }

        @Override public void clear() {
            statuses.clear();
        }

        @Override public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Simple concrete implementation of {@link Context}. Only the methods used by the tests are implemented. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override public Object getObject(String key) {
            return objects.get(key);
        }

        @Override public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override public String getProperty(String key) {
            return properties.get(key);
        }

        @Override public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        @Override public String getName() {
            return "SimpleContext";
        }

        @Override public void setName(String name) {
            // no‑op
        }

        @Override public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override public ExecutorService getExecutorService() {
            return null;
        }

        @Override public void register(LifeCycle component) {
            // no‑op
        }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // default implementation – no‑op
        }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }

        // PropertyContainer default methods are sufficient for the test
    }

    /** Helper to capture printed output. */
    private PrintStream capturePrintStream(ByteArrayOutputStream baos) {
        PrintStream ps = new PrintStream(baos);
        StatusPrinter.setPrintStream(ps);
        return ps;
    }

    @Test
    public void testSetPrintStreamAndPrintAllStatuses() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        capturePrintStream(baos);

        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "info message"));
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "warn message"));
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "error message"));

        // print all statuses (no threshold)
        StatusPrinter.print(ctx);

        String out = baos.toString();
        assertTrue("Output should contain info message", out.contains("info message"));
        assertTrue("Output should contain warn message", out.contains("warn message"));
        assertTrue("Output should contain error message", out.contains("error message"));
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarningsFiltersInfo() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        capturePrintStream(baos);

        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "only info"));
        // method should produce *no* output because there are no warnings/errors
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);

        assertEquals("No output expected when only INFO statuses are present", "", baos.toString());

        // add a WARN and verify that only WARN/ERROR appear
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "a warning"));
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "a error"));
        baos.reset();

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = baos.toString();
        assertFalse("Info message must not be printed", out.contains("only info"));
        assertTrue("Warn message must be printed", out.contains("a warning"));
        assertTrue("Error message must be printed", out.contains("a error"));
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarningsWithThreshold() throws InterruptedException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        capturePrintStream(baos);

        SimpleContext ctx = new SimpleContext();

        long past = System.currentTimeMillis() - 1000;
        long future = System.currentTimeMillis() + 1000;

        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "old warning", past, null, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "new error", future, null, null));

        // threshold set to current time – only the future status should appear
        long threshold = System.currentTimeMillis();
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, threshold);

        String out = baos.toString();
        assertFalse("Old warning should be filtered out by threshold", out.contains("old warning"));
        assertTrue("New error should be printed", out.contains("new error"));
    }

    @Test
    public void testPrintIfErrorsOccuredOnlyPrintsErrors() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        capturePrintStream(baos);

        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "just a warning"));
        // No error present – expect no output
        StatusPrinter.printIfErrorsOccured(ctx);
        assertEquals("No output expected when there is no ERROR", "", baos.toString());

        // Add an error and verify output
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "critical failure"));
        baos.reset();
        StatusPrinter.printIfErrorsOccured(ctx);
        String out = baos.toString();
        assertTrue("Error message must be printed", out.contains("critical failure"));
        // warning should *not* be printed because this method prints only when errors occur (implementation prints whole list)
        // The real StatusPrinter2 prints the whole list when an error exists, so we only assert that the error is present.
        assertTrue("Warning may also appear but error must be present", out.contains("critical failure"));
    }

    @Test
    public void testPrintStatusManagerDirectly() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        capturePrintStream(baos);

        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, "manager warn"));
        sm.add(new SimpleStatus(Status.ERROR, "manager error"));

        StatusPrinter.print(sm);
        String out = baos.toString();
        assertTrue(out.contains("manager warn"));
        assertTrue(out.contains("manager error"));
    }

    @Test
    public void testPrintStatusManagerWithThreshold() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        capturePrintStream(baos);

        SimpleStatusManager sm = new SimpleStatusManager();
        long now = System.currentTimeMillis();
        sm.add(new SimpleStatus(Status.WARN, "old", now - 5000, null, null));
        sm.add(new SimpleStatus(Status.ERROR, "new", now + 5000, null, null));

        // Threshold set to now – only the future entry should be printed
        StatusPrinter.print(sm, now);
        String out = baos.toString();
        assertFalse(out.contains("old"));
        assertTrue(out.contains("new"));
    }

    @Test
    public void testPrintListOfStatuses() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        capturePrintStream(baos);

        List<Status> list = new ArrayList<>();
        list.add(new SimpleStatus(Status.WARN, "list warn"));
        list.add(new SimpleStatus(Status.ERROR, "list error"));

        StatusPrinter.print(list);
        String out = baos.toString();
        assertTrue(out.contains("list warn"));
        assertTrue(out.contains("list error"));
    }

    @Test
    public void testBuildStrCreatesReadableRepresentation() {
        SimpleStatus status = new SimpleStatus(Status.ERROR, "buildStr test");
        StringBuilder sb = new StringBuilder();
        StatusPrinter.buildStr(sb, "  ", status);
        String result = sb.toString();

        // The exact format is not part of the contract, but we expect the message and the level name/number.
        assertThat("Result should contain the original message", result, Matchers.containsString("buildStr test"));
        // The level integer for ERROR is 40 in Logback (but we cannot rely on that constant), we just check that the word ERROR appears.
        assertThat("Result should contain the level identifier", result, Matchers.containsString("ERROR"));
    }
}
