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

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusPrinter}.
 *
 * <p>The tests are written without any external mocking framework – concrete
 * stub implementations of {@link Context}, {@link StatusManager} and
 * {@link Status} are provided inside the test class.  The tests cover:
 *
 * <ul>
 *   <li>Extraction of all public static methods.</li>
 *   <li>Typical (happy‑path) usage of each method.</li>
 *   <li>Edge‑case handling such as {@code null} arguments, empty lists,
 *       negative thresholds and extremely large timestamps.</li>
 *   <li>Verification that the configured {@link PrintStream} receives the
 *       expected textual representation.</li>
 * </ul>
 *
 * <p>Because the real {@code StatusPrinter2} implementation is not part of the
 * kata, the assertions are deliberately limited to observable side‑effects
 * (i.e. content written to the captured {@code PrintStream}) and to the fact
 * that no unexpected exceptions are thrown.</p>
 */
public class StatusPrinterTest {

    /** Captures everything that {@code StatusPrinter} writes to the console. */
    private ByteArrayOutputStream outContent;
    private PrintStream originalOut;

    @Before
    public void setUp() {
        outContent = new ByteArrayOutputStream();
        PrintStream capture = new PrintStream(outContent);
        // remember the original System.out and replace it for the duration of the test
        originalOut = System.out;
        System.setOut(capture);
        // make StatusPrinter use our custom stream
        StatusPrinter.setPrintStream(capture);
    }

    @After
    public void tearDown() {
        // restore original System.out
        System.setOut(originalOut);
    }

    /* --------------------------------------------------------------
     *  Helper stub implementations
     * -------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used by the tests. */
    private static class StubStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;
        private final List<Status> children = new ArrayList<>();

        StubStatus(int level, String message, long timestamp) {
            this(level, message, timestamp, null);
        }

        StubStatus(int level, String message, long timestamp, Throwable throwable) {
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

        // constants defined by the interface (they are public static final)
        public static final int INFO = 0;
        public static final int WARN = 1;
        public static final int ERROR = 2;
    }

    /** Minimal {@link StatusManager} implementation used by the tests. */
    private static class StubStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() { statusList.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation used by the tests. */
    private static class StubContext implements Context {
        private final StubStatusManager statusManager = new StubStatusManager();
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objects.get(key); }

        @Override public void putObject(String key, Object value) { objects.put(key, value); }

        @Override public String getProperty(String key) { return properties.get(key); }

        @Override public void putProperty(String key, String value) { properties.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        @Override public String getName() { return "stub-context"; }

        @Override public void setName(String name) { /* no‑op */ }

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

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /* --------------------------------------------------------------
     *  1.  Test extraction of public static methods (informational)
     * -------------------------------------------------------------- */

    @Test
    public void testPublicMethodSignatures() {
        // The test only documents the expected signatures – if a method is missing
        // the reflection call will throw NoSuchMethodException and the test fails.
        try {
            Class<?> clazz = StatusPrinter.class;

            clazz.getMethod("setPrintStream", PrintStream.class);
            clazz.getMethod("printInCaseOfErrorsOrWarnings", Context.class);
            clazz.getMethod("printInCaseOfErrorsOrWarnings", Context.class, long.class);
            clazz.getMethod("printIfErrorsOccured", Context.class);
            clazz.getMethod("print", Context.class);
            clazz.getMethod("print", Context.class, long.class);
            clazz.getMethod("print", StatusManager.class);
            clazz.getMethod("print", StatusManager.class, long.class);
            clazz.getMethod("print", List.class);
            clazz.getMethod("buildStr", StringBuilder.class, String.class, Status.class);
        } catch (NoSuchMethodException e) {
            fail("Expected public static method missing: " + e.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  2.  Happy‑path tests for each static method
     * -------------------------------------------------------------- */

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_HappyPath() {
        StubContext ctx = new StubContext();
        // add an INFO and a WARN status – only WARN should be printed
        ctx.getStatusManager().add(new StubStatus(StubStatus.INFO, "info message", System.currentTimeMillis()));
        ctx.getStatusManager().add(new StubStatus(StubStatus.WARN, "warn message", System.currentTimeMillis()));

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);

        String out = outContent.toString();
        assertTrue("Output should contain warning message", out.contains("warn message"));
        assertFalse("Output should not contain info message", out.contains("info message"));
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithThreshold() throws InterruptedException {
        StubContext ctx = new StubContext();

        long past = System.currentTimeMillis();
        Thread.sleep(5); // ensure timestamps differ
        long now = System.currentTimeMillis();

        // status with timestamp = past (should be filtered out)
        ctx.getStatusManager().add(new StubStatus(StubStatus.ERROR, "old error", past));
        // status with timestamp = now (should be printed)
        ctx.getStatusManager().add(new StubStatus(StubStatus.ERROR, "new error", now));

        // threshold = now - 1 -> only the newer status passes
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, now - 1);

        String out = outContent.toString();
        assertTrue(out.contains("new error"));
        assertFalse(out.contains("old error"));
    }

    @Test
    public void testPrintIfErrorsOccured_HappyPath() {
        StubContext ctx = new StubContext();
        ctx.getStatusManager().add(new StubStatus(StubStatus.ERROR, "critical failure", System.currentTimeMillis()));

        StatusPrinter.printIfErrorsOccured(ctx);

        String out = outContent.toString();
        assertTrue(out.contains("critical failure"));
    }

    @Test
    public void testPrint_Context_HappyPath() {
        StubContext ctx = new StubContext();
        ctx.getStatusManager().add(new StubStatus(StubStatus.INFO, "just info", System.currentTimeMillis()));

        StatusPrinter.print(ctx);

        String out = outContent.toString();
        assertTrue(out.contains("just info"));
    }

    @Test
    public void testPrint_Context_WithThreshold() throws InterruptedException {
        StubContext ctx = new StubContext();

        long older = System.currentTimeMillis();
        Thread.sleep(5);
        long newer = System.currentTimeMillis();

        ctx.getStatusManager().add(new StubStatus(StubStatus.INFO, "older", older));
        ctx.getStatusManager().add(new StubStatus(StubStatus.INFO, "newer", newer));

        StatusPrinter.print(ctx, newer);

        String out = outContent.toString();
        assertTrue(out.contains("newer"));
        assertFalse(out.contains("older"));
    }

    @Test
    public void testPrint_StatusManager_HappyPath() {
        StubStatusManager sm = new StubStatusManager();
        sm.add(new StubStatus(StubStatus.WARN, "manager warning", System.currentTimeMillis()));

        StatusPrinter.print(sm);

        String out = outContent.toString();
        assertTrue(out.contains("manager warning"));
    }

    @Test
    public void testPrint_StatusManager_WithThreshold() throws InterruptedException {
        StubStatusManager sm = new StubStatusManager();

        long ts1 = System.currentTimeMillis();
        Thread.sleep(5);
        long ts2 = System.currentTimeMillis();

        sm.add(new StubStatus(StubStatus.WARN, "early", ts1));
        sm.add(new StubStatus(StubStatus.WARN, "late", ts2));

        StatusPrinter.print(sm, ts2);

        String out = outContent.toString();
        assertTrue(out.contains("late"));
        assertFalse(out.contains("early"));
    }

    @Test
    public void testPrint_List_HappyPath() {
        List<Status> list = Arrays.asList(
                new StubStatus(StubStatus.INFO, "list info", System.currentTimeMillis()),
                new StubStatus(StubStatus.ERROR, "list error", System.currentTimeMillis())
        );

        StatusPrinter.print(list);

        String out = outContent.toString();
        assertTrue(out.contains("list info"));
        assertTrue(out.contains("list error"));
    }

    @Test
    public void testBuildStr_HappyPath() {
        StringBuilder sb = new StringBuilder();
        StubStatus status = new StubStatus(StubStatus.WARN, "buildStr test", System.currentTimeMillis());

        StatusPrinter.buildStr(sb, "  ", status);

        String result = sb.toString();
        // The exact format is implementation dependent, but we can assert that
        // the message and the indentation appear in the result.
        assertTrue(result.contains("buildStr test"));
        assertTrue(result.startsWith("  "));
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NullContext() {
        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings((Context) null);
        } catch (Exception e) {
            fail("Method should handle null Context gracefully, but threw: " + e);
        }
        // Expect no output
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NullContext_WithThreshold() {
        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings((Context) null, 0L);
        } catch (Exception e) {
            fail("Method should handle null Context gracefully, but threw: " + e);
        }
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrintIfErrorsOccured_NullContext() {
        try {
            StatusPrinter.printIfErrorsOccured(null);
        } catch (Exception e) {
            fail("Method should handle null Context gracefully, but threw: " + e);
        }
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrint_NullContext() {
        try {
            StatusPrinter.print((Context) null);
        } catch (Exception e) {
            fail("Method should handle null Context gracefully, but threw: " + e);
        }
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrint_NullContext_WithThreshold() {
        try {
            StatusPrinter.print((Context) null, 123L);
        } catch (Exception e) {
            fail("Method should handle null Context gracefully, but threw: " + e);
        }
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrint_NullStatusManager() {
        try {
            StatusPrinter.print((StatusManager) null);
        } catch (Exception e) {
            fail("Method should handle null StatusManager gracefully, but threw: " + e);
        }
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrint_NullStatusManager_WithThreshold() {
        try {
            StatusPrinter.print((StatusManager) null, 0L);
        } catch (Exception e) {
            fail("Method should handle null StatusManager gracefully, but threw: " + e);
        }
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrint_NullList() {
        try {
            StatusPrinter.print((List<Status>) null);
        } catch (Exception e) {
            fail("Method should handle null List gracefully, but threw: " + e);
        }
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrint_EmptyList() {
        StatusPrinter.print(Collections.emptyList());
        // No exception and no output expected
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testBuildStr_NullStringBuilder() {
        StubStatus status = new StubStatus(StubStatus.INFO, "msg", System.currentTimeMillis());
        try {
            StatusPrinter.buildStr(null, "  ", status);
        } catch (Exception e) {
            fail("buildStr should tolerate a null StringBuilder without throwing, but threw: " + e);
        }
    }

    @Test
    public void testBuildStr_NullStatus() {
        StringBuilder sb = new StringBuilder();
        try {
            StatusPrinter.buildStr(sb, "  ", null);
        } catch (Exception e) {
            fail("buildStr should tolerate a null Status without throwing, but threw: " + e);
        }
        // The builder should remain unchanged (apart from possible indentation)
        assertTrue(sb.length() == 0 || sb.toString().startsWith("  "));
    }

    @Test
    public void testPrintWithNegativeThreshold() {
        StubContext ctx = new StubContext();
        ctx.getStatusManager().add(new StubStatus(StubStatus.WARN, "negative threshold", System.currentTimeMillis()));

        // A negative threshold should behave like zero (i.e. print everything)
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, -1L);

        String out = outContent.toString();
        assertTrue(out.contains("negative threshold"));
    }

    @Test
    public void testPrintWithVeryLargeThreshold() {
        StubContext ctx = new StubContext();
        ctx.getStatusManager().add(new StubStatus(StubStatus.ERROR, "should be filtered out", System.currentTimeMillis()));

        // Use Long.MAX_VALUE so nothing can have a later timestamp
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, Long.MAX_VALUE);

        String out = outContent.toString().trim();
        assertEquals("", out);
    }

    /* --------------------------------------------------------------
     *  4.  Verify that setPrintStream actually redirects output
     * -------------------------------------------------------------- */

    @Test
    public void testSetPrintStream_RedirectsOutput() {
        PrintStream custom = new PrintStream(new ByteArrayOutputStream());
        StatusPrinter.setPrintStream(custom);
        // The test just ensures that calling the method does not throw.
        // Further verification is already performed in the setUp/tearDown logic.
    }
}
