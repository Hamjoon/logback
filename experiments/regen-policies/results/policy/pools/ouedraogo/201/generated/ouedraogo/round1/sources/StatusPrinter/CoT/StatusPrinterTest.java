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

    /*** Helper classes ***/

    /** Minimal {@link Status} implementation used only for testing. */
    private static class TestStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        TestStatus(int level, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public void add(Status child) { children.add(child); }
        @Override public boolean remove(Status child) { return children.remove(child); }
        @Override public Iterator<Status> iterator() { return children.iterator(); }
    }

    /** Minimal {@link StatusManager} implementation used only for testing. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation used only for testing. */
    private static class TestContext implements Context {
        private final TestStatusManager sm = new TestStatusManager();
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private String name = "testContext";

        @Override public StatusManager getStatusManager() { return sm; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // PropertyContainer methods (default) are inherited, no need to implement.
    }

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream testPrintStream = new PrintStream(outContent);
    private PrintStream originalPrintStream;

    @Before
    public void setUp() {
        // Preserve original stream and replace with our test stream
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @After
    public void tearDown() {
        // Restore original stream
        StatusPrinter.setPrintStream(originalPrintStream);
        outContent.reset();
    }

    /*** 1. List of public methods (extracted) ***/
    // public static void setPrintStream(PrintStream)
    // public static void printInCaseOfErrorsOrWarnings(Context)
    // public static void printInCaseOfErrorsOrWarnings(Context,long)
    // public static void printIfErrorsOccured(Context)
    // public static void print(Context)
    // public static void print(Context,long)
    // public static void print(StatusManager)
    // public static void print(StatusManager,long)
    // public static void print(List<Status>)
    // public static void buildStr(StringBuilder,String,Status)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testSetPrintStream_ChangesOutputDestination() {
        // Write directly via the singleton to ensure the stream was changed
        StatusPrinter.print(new TestContext()); // no statuses -> no output but no exception
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrint_IncludesAllStatuses() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(Status.INFO, "info message", null, System.currentTimeMillis()));
        ctx.getStatusManager().add(new TestStatus(Status.WARN, "warn message", null, System.currentTimeMillis()));
        ctx.getStatusManager().add(new TestStatus(Status.ERROR, "error message", null, System.currentTimeMillis()));

        StatusPrinter.print(ctx);
        String out = outContent.toString();

        assertTrue(out.contains("info message"));
        assertTrue(out.contains("warn message"));
        assertTrue(out.contains("error message"));
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_FiltersInfo() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(Status.INFO, "info only", null, System.currentTimeMillis()));
        ctx.getStatusManager().add(new TestStatus(Status.WARN, "a warning", null, System.currentTimeMillis()));

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = outContent.toString();

        assertFalse(out.contains("info only"));
        assertTrue(out.contains("a warning"));
    }

    @Test
    public void testPrintIfErrorsOccured_OnlyErrorsPrinted() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(Status.WARN, "just a warning", null, System.currentTimeMillis()));
        ctx.getStatusManager().add(new TestStatus(Status.ERROR, "critical error", null, System.currentTimeMillis()));

        StatusPrinter.printIfErrorsOccured(ctx);
        String out = outContent.toString();

        assertFalse(out.contains("just a warning"));
        assertTrue(out.contains("critical error"));
    }

    @Test
    public void testPrint_WithThreshold_FiltersOldEvents() throws InterruptedException {
        TestContext ctx = new TestContext();

        long now = System.currentTimeMillis();
        ctx.getStatusManager().add(new TestStatus(Status.ERROR, "old error", null, now - 10000));
        ctx.getStatusManager().add(new TestStatus(Status.ERROR, "new error", null, now + 10));

        // threshold = now, should keep only the "new error"
        StatusPrinter.print(ctx, now);
        String out = outContent.toString();

        assertFalse(out.contains("old error"));
        assertTrue(out.contains("new error"));
    }

    @Test
    public void testPrint_StatusManagerDirectly() {
        TestStatusManager sm = new TestStatusManager();
        sm.add(new TestStatus(Status.WARN, "direct warn", null, System.currentTimeMillis()));
        sm.add(new TestStatus(Status.ERROR, "direct error", null, System.currentTimeMillis()));

        StatusPrinter.print(sm);
        String out = outContent.toString();

        assertTrue(out.contains("direct warn"));
        assertTrue(out.contains("direct error"));
    }

    @Test
    public void testPrint_ListOfStatuses() {
        List<Status> list = new ArrayList<>();
        list.add(new TestStatus(Status.INFO, "list info", null, System.currentTimeMillis()));
        list.add(new TestStatus(Status.ERROR, "list error", null, System.currentTimeMillis()));

        StatusPrinter.print(list);
        String out = outContent.toString();

        assertTrue(out.contains("list info"));
        assertTrue(out.contains("list error"));
    }

    @Test
    public void testBuildStr_ConstructsReadableString() {
        StringBuilder sb = new StringBuilder();
        Status status = new TestStatus(Status.WARN, "builder test", null, System.currentTimeMillis());

        StatusPrinter.buildStr(sb, "  ", status);
        String result = sb.toString();

        // The exact format is implementation‑dependent, but we expect the message to appear
        assertTrue(result.contains("builder test"));
        // indentation should be present at the beginning
        assertTrue(result.startsWith("  "));
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test(expected = NullPointerException.class)
    public void testPrint_NullContext_ThrowsException() {
        StatusPrinter.print((Context) null);
    }

    @Test(expected = NullPointerException.class)
    public void testPrintInCaseOfErrorsOrWarnings_NullContext_ThrowsException() {
        StatusPrinter.printInCaseOfErrorsOrWarnings((Context) null);
    }

    @Test
    public void testPrint_EmptyStatusList_ProducesNoOutput() {
        StatusPrinter.print(Collections.emptyList());
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NegativeThreshold_ActsAsZero() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(Status.WARN, "negative threshold warn", null, System.currentTimeMillis()));
        // Using a negative threshold should behave like 0 (i.e., include all)
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, -1L);
        String out = outContent.toString();
        assertTrue(out.contains("negative threshold warn"));
    }

    @Test
    public void testPrint_StatusWithNullMessage_HandlesGracefully() {
        TestContext ctx = new TestContext();
        ctx.getStatusManager().add(new TestStatus(Status.ERROR, null, null, System.currentTimeMillis()));
        StatusPrinter.print(ctx);
        // No exception should be thrown; the output may contain "null" or be empty
        String out = outContent.toString();
        // We only assert that the call succeeded
        assertNotNull(out);
    }

    @Test
    public void testPrint_StatusWithThrowable_IncludesStackTraceInfo() {
        TestContext ctx = new TestContext();
        Exception ex = new IllegalArgumentException("bad arg");
        ctx.getStatusManager().add(new TestStatus(Status.ERROR, "exception status", ex, System.currentTimeMillis()));
        StatusPrinter.print(ctx);
        String out = outContent.toString();
        assertTrue(out.contains("IllegalArgumentException"));
        assertTrue(out.contains("bad arg"));
    }
}
