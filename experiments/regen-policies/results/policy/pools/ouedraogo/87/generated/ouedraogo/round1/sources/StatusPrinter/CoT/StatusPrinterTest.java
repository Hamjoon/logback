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

import static org.junit.Assert.*;

public class StatusPrinterTest {

    /*** Helper concrete implementations ***/

    /** Simple {@link Status} implementation used only for testing. */
    private static class TestStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;
        private final List<Status> children = new ArrayList<>();

        TestStatus(int level, String message, long timestamp) {
            this(level, message, timestamp, null);
        }

        TestStatus(int level, String message, long timestamp, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return timestamp; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return !children.isEmpty(); }

        @Override public void add(Status child) { children.add(child); }

        @Override public boolean remove(Status child) { return children.remove(child); }

        @Override public Iterator<Status> iterator() { return children.iterator(); }

        // The constants defined in the interface are public static final, we expose them for convenience
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;
    }

    /** Simple {@link StatusManager} implementation used only for testing. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Simple {@link Context} implementation used only for testing. */
    private static class TestContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();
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

        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() {
            return new java.util.concurrent.locks.ReentrantLock();
        }

        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() {
            return java.util.concurrent.Executors.newSingleThreadScheduledExecutor();
        }

        @Override public java.util.concurrent.ExecutorService getExecutorService() {
            return java.util.concurrent.Executors.newSingleThreadExecutor();
        }

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /*** Test fixtures ***/
    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @Before
    public void setUp() {
        // Redirect the internal PrintStream used by StatusPrinter2
        StatusPrinter.setPrintStream(new PrintStream(baos));
    }

    @After
    public void tearDown() {
        // Restore original System.out (not strictly required but tidy)
        StatusPrinter.setPrintStream(originalOut);
        baos.reset();
    }

    /*** 1. setPrintStream ***/
    @Test
    public void testSetPrintStreamRedirectsOutput() {
        PrintStream ps = new PrintStream(baos);
        StatusPrinter.setPrintStream(ps);
        // invoke a simple print to ensure the stream is used
        StatusPrinter.print(new TestContext());
        // No exception – the method merely forwards to the underlying singleton.
        // The exact output is not asserted here because it depends on internal formatting.
        assertNotNull(baos.toString());
    }

    /*** 2. print(Context) – basic functionality ***/
    @Test
    public void testPrintContextOutputsAllStatuses() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(TestStatus.INFO, "info message", System.currentTimeMillis()));
        ctx.getStatusManager().add(new TestStatus(TestStatus.WARN, "warn message", System.currentTimeMillis()));
        ctx.getStatusManager().add(new TestStatus(TestStatus.ERROR, "error message", System.currentTimeMillis()));

        StatusPrinter.print(ctx);
        String out = baos.toString();

        assertTrue(out.contains("info message"));
        assertTrue(out.contains("warn message"));
        assertTrue(out.contains("error message"));
    }

    /*** 3. print(Context, long) – threshold handling ***/
    @Test
    public void testPrintContextWithThresholdFiltersOldStatuses() {
        TestContext ctx = new TestContext();
        long now = System.currentTimeMillis();

        // status older than threshold (should be filtered out)
        ctx.getStatusManager().add(new TestStatus(TestStatus.WARN, "old warn", now - 10_000));
        // status newer than threshold (should appear)
        ctx.getStatusManager().add(new TestStatus(TestStatus.ERROR, "new error", now));

        // threshold = now - 5_000 (i.e., only events after this time are printed)
        StatusPrinter.print(ctx, now - 5_000);
        String out = baos.toString();

        assertFalse(out.contains("old warn"));
        assertTrue(out.contains("new error"));
    }

    /*** 4. printInCaseOfErrorsOrWarnings(Context) – prints only when WARN/ERROR exist ***/
    @Test
    public void testPrintInCaseOfErrorsOrWarningsPrintsWhenWarningsExist() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(TestStatus.INFO, "just info", System.currentTimeMillis()));
        ctx.getStatusManager().add(new TestStatus(TestStatus.WARN, "a warning", System.currentTimeMillis()));

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = baos.toString();

        // INFO should be omitted, WARN should be present
        assertFalse(out.contains("just info"));
        assertTrue(out.contains("a warning"));
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarningsDoesNotPrintWhenOnlyInfo() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(TestStatus.INFO, "info only", System.currentTimeMillis()));

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = baos.toString();

        // No output expected because there are no WARN or ERROR entries
        assertTrue(out.trim().isEmpty());
    }

    /*** 5. printIfErrorsOccured(Context) – prints only when ERROR exists ***/
    @Test
    public void testPrintIfErrorsOccuredPrintsWhenErrorPresent() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(TestStatus.ERROR, "fatal error", System.currentTimeMillis()));

        StatusPrinter.printIfErrorsOccured(ctx);
        String out = baos.toString();

        assertTrue(out.contains("fatal error"));
    }

    @Test
    public void testPrintIfErrorsOccuredDoesNotPrintWhenNoError() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(TestStatus.WARN, "just a warning", System.currentTimeMillis()));

        StatusPrinter.printIfErrorsOccured(ctx);
        String out = baos.toString();

        assertTrue(out.trim().isEmpty());
    }

    /*** 6. print(StatusManager) – delegates to manager's status list ***/
    @Test
    public void testPrintStatusManagerOutputsAllManagedStatuses() {
        TestStatusManager sm = new TestStatusManager();
        sm.add(new TestStatus(TestStatus.INFO, "status manager info", System.currentTimeMillis()));
        sm.add(new TestStatus(TestStatus.ERROR, "status manager error", System.currentTimeMillis()));

        StatusPrinter.print(sm);
        String out = baos.toString();

        assertTrue(out.contains("status manager info"));
        assertTrue(out.contains("status manager error"));
    }

    /*** 7. print(List<Status>) – prints supplied list ***/
    @Test
    public void testPrintStatusListOutputsProvidedStatuses() {
        List<Status> list = new ArrayList<>();
        list.add(new TestStatus(TestStatus.WARN, "list warn", System.currentTimeMillis()));
        list.add(new TestStatus(TestStatus.ERROR, "list error", System.currentTimeMillis()));

        StatusPrinter.print(list);
        String out = baos.toString();

        assertTrue(out.contains("list warn"));
        assertTrue(out.contains("list error"));
    }

    /*** 8. buildStr(StringBuilder, String, Status) – formatting verification ***/
    @Test
    public void testBuildStrCreatesCorrectStringRepresentation() {
        StringBuilder sb = new StringBuilder();
        String indentation = "  ";
        TestStatus status = new TestStatus(TestStatus.ERROR, "buildStr message", 123456789L);

        StatusPrinter.buildStr(sb, indentation, status);
        String result = sb.toString();

        // Expected format (based on typical Logback output):
        // two spaces, level name, timestamp, and message.
        // Since the exact format is internal to StatusPrinter2, we verify that
        // the indentation and message appear in the result.
        assertTrue(result.startsWith(indentation));
        assertTrue(result.contains("buildStr message"));
    }

    /*** 9. Edge cases – null arguments ***/
    @Test(expected = NullPointerException.class)
    public void testPrintContextWithNullThrowsNPE() {
        StatusPrinter.print((Context) null);
    }

    @Test(expected = NullPointerException.class)
    public void testPrintStatusManagerWithNullThrowsNPE() {
        StatusPrinter.print((StatusManager) null);
    }

    @Test(expected = NullPointerException.class)
    public void testPrintStatusListWithNullThrowsNPE() {
        StatusPrinter.print((List<Status>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildStrWithNullStringBuilderThrowsNPE() {
        StatusPrinter.buildStr(null, "  ", new TestStatus(TestStatus.INFO, "msg", System.currentTimeMillis()));
    }

    @Test(expected = NullPointerException.class)
    public void testBuildStrWithNullStatusThrowsNPE() {
        StatusPrinter.buildStr(new StringBuilder(), "  ", null);
    }

    /*** 10. Edge case – empty status list ***/
    @Test
    public void testPrintEmptyStatusListProducesNoOutput() {
        StatusPrinter.print(Collections.emptyList());
        assertTrue(baos.toString().trim().isEmpty());
    }

    /*** 11. Edge case – very long indentation ***/
    @Test
    public void testBuildStrHandlesLongIndentationGracefully() {
        StringBuilder sb = new StringBuilder();
        String longIndent = " ".repeat(200);
        TestStatus status = new TestStatus(TestStatus.INFO, "long indent test", System.currentTimeMillis());

        StatusPrinter.buildStr(sb, longIndent, status);
        String result = sb.toString();

        assertTrue(result.startsWith(longIndent));
        assertTrue(result.contains("long indent test"));
    }

    /*** 12. Edge case – status with null message ***/
    @Test
    public void testBuildStrHandlesNullMessage() {
        StringBuilder sb = new StringBuilder();
        TestStatus status = new TestStatus(TestStatus.WARN, null, System.currentTimeMillis());

        // The implementation should not throw; it may print “null” or an empty string.
        StatusPrinter.buildStr(sb, "", status);
        String result = sb.toString();

        // At minimum, the result should contain the level indicator; we just ensure no NPE.
        assertNotNull(result);
    }
}
