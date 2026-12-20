package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

import static org.junit.Assert.*;

public class StatusPrinterTest {

    /* --------------------------------------------------------------------- *
     *  Helper concrete implementations of the Logback interfaces used in the *
     *  tests.  They are deliberately minimal – only the methods required by   *
     *  the test suite are implemented.                                      *
     * --------------------------------------------------------------------- */

    /** Simple {@link Context} implementation that only supports name & manager. */
    private static class SimpleContext implements Context {
        private final String name;
        private final StatusManager statusManager;

        SimpleContext(String name, StatusManager sm) {
            this.name = name;
            this.statusManager = sm;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { /* not needed */ }

        @Override public StatusManager getStatusManager() { return statusManager; }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented to satisfy the interface contract.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} implementation that stores statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Simple {@link Status} implementation that can have children and a throwable. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;
        private final Object origin;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message, long timestamp, Throwable throwable, Object origin) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.throwable = throwable;
            this.origin = origin;
        }

        SimpleStatus(int level, String message, long timestamp) {
            this(level, message, timestamp, null, null);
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

        // The three constants are defined by the interface; we simply expose them.
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

        @Override public String toString() {
            // Mimic the default toString of the real StatusBase – only the message is needed.
            return message;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test fixtures: a ByteArrayOutputStream that captures everything      *
     *  printed by StatusPrinter.                                            *
     * --------------------------------------------------------------------- */

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private PrintStream originalPrintStream;

    @Before
    public void setUp() {
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(new PrintStream(outContent));
    }

    @After
    public void tearDown() {
        StatusPrinter.setPrintStream(originalPrintStream);
        outContent.reset();
    }

    /* --------------------------------------------------------------------- *
     *  1. setPrintStream – basic sanity check                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testSetPrintStream() {
        // Use the already‑set stream (outContent) – invoke any public method that prints.
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, "info message", System.currentTimeMillis()));
        StatusPrinter.print(sm);
        String result = outContent.toString().trim();
        assertTrue("Output should contain the info message", result.contains("info message"));
    }

    /* --------------------------------------------------------------------- *
     *  2. printInCaseOfErrorsOrWarnings – null context                       *
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testPrintInCaseOfErrorsOrWarnings_NullContext() {
        StatusPrinter.printInCaseOfErrorsOrWarnings(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPrintInCaseOfErrorsOrWarnings_NullContextWithThreshold() {
        StatusPrinter.printInCaseOfErrorsOrWarnings(null, 0L);
    }

    /* --------------------------------------------------------------------- *
     *  3. printInCaseOfErrorsOrWarnings – context without a manager         *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoStatusManager() {
        SimpleContext ctx = new SimpleContext("testCtx", null);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = outContent.toString().trim();
        assertTrue(out.contains("WARN: Context named \"testCtx\" has no status manager"));
    }

    /* --------------------------------------------------------------------- *
     *  4. printInCaseOfErrorsOrWarnings – warning level triggers printing *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithWarnStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, "warn msg", System.currentTimeMillis()));
        SimpleContext ctx = new SimpleContext("ctxWithWarn", sm);

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = outContent.toString();
        assertTrue(out.contains("warn msg"));
    }

    /* --------------------------------------------------------------------- *
     *  5. printIfErrorsOccured – null context                                 *
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testPrintIfErrorsOccured_NullContext() {
        StatusPrinter.printIfErrorsOccured(null);
    }

    /* --------------------------------------------------------------------- *
     *  6. printIfErrorsOccured – no manager                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintIfErrorsOccured_NoStatusManager() {
        SimpleContext ctx = new SimpleContext("noMgr", null);
        StatusPrinter.printIfErrorsOccured(ctx);
        String out = outContent.toString().trim();
        assertTrue(out.contains("WARN: Context named \"noMgr\" has no status manager"));
    }

    /* --------------------------------------------------------------------- *
     *  7. printIfErrorsOccured – error level triggers printing               *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintIfErrorsOccured_WithErrorStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.ERROR, "error msg", System.currentTimeMillis()));
        SimpleContext ctx = new SimpleContext("ctxWithError", sm);

        StatusPrinter.printIfErrorsOccured(ctx);
        String out = outContent.toString();
        assertTrue(out.contains("error msg"));
    }

    /* --------------------------------------------------------------------- *
     *  8. print(Context) – null context                                        *
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testPrintContext_Null() {
        StatusPrinter.print((Context) null);
    }

    /* --------------------------------------------------------------------- *
     *  9. print(Context) – manager missing                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintContext_NoManager() {
        SimpleContext ctx = new SimpleContext("noMgrCtx", null);
        StatusPrinter.print(ctx);
        String out = outContent.toString().trim();
        assertTrue(out.contains("WARN: Context named \"noMgrCtx\" has no status manager"));
    }

    /* --------------------------------------------------------------------- *
     * 10. print(Context,long) – threshold filtering                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintContext_WithThreshold() throws InterruptedException {
        SimpleStatusManager sm = new SimpleStatusManager();
        long now = System.currentTimeMillis();
        // older status (should be filtered out)
        sm.add(new SimpleStatus(Status.WARN, "old", now - 10_000));
        // recent status (should appear)
        sm.add(new SimpleStatus(Status.WARN, "new", now));
        SimpleContext ctx = new SimpleContext("thresholdCtx", sm);

        // threshold = now - 5_000 -> only the "new" status survives
        StatusPrinter.print(ctx, now - 5_000);
        String out = outContent.toString();
        assertTrue(out.contains("new"));
        assertFalse(out.contains("old"));
    }

    /* --------------------------------------------------------------------- *
     * 11. print(StatusManager) – simple manager                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintStatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, "info1", System.currentTimeMillis()));
        sm.add(new SimpleStatus(Status.ERROR, "error1", System.currentTimeMillis()));
        StatusPrinter.print(sm);
        String out = outContent.toString();
        assertTrue(out.contains("info1"));
        assertTrue(out.contains("error1"));
    }

    /* --------------------------------------------------------------------- *
     * 12. print(StatusManager,long) – threshold works                         *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintStatusManager_WithThreshold() {
        SimpleStatusManager sm = new SimpleStatusManager();
        long base = System.currentTimeMillis();
        sm.add(new SimpleStatus(Status.INFO, "first", base - 1000));
        sm.add(new SimpleStatus(Status.WARN, "second", base));
        // threshold = base - 500 => only "second" should be printed
        StatusPrinter.print(sm, base - 500);
        String out = outContent.toString();
        assertTrue(out.contains("second"));
        assertFalse(out.contains("first"));
    }

    /* --------------------------------------------------------------------- *
     * 13. print(List<Status>) – null list prints empty line                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintNullStatusList() {
        StatusPrinter.print((List<Status>) null);
        String out = outContent.toString();
        // The printed line is just a line‑separator, i.e. empty string after trim
        assertEquals("", out.trim());
    }

    /* --------------------------------------------------------------------- *
     * 14. buildStr – verifies date, prefix, throwable handling and children   *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuildStr_WithChildrenAndThrowable() {
        // parent status (WARN) with a child (INFO) and a throwable
        Throwable t = new IllegalArgumentException("bad arg");
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent message", System.currentTimeMillis(), t, this);
        SimpleStatus child = new SimpleStatus(Status.INFO, "child message", System.currentTimeMillis());
        parent.add(child);

        StringBuilder sb = new StringBuilder();
        StatusPrinter.buildStr(sb, "", parent);
        String result = sb.toString();

        // 1) Date prefix must be present (HH:mm:ss,SSS format)
        assertTrue("Result should contain a time stamp", result.matches("(?s).*\\d{2}:\\d{2}:\\d{2},\\d{3} .*"));

        // 2) Correct prefix for a node with children: "+ "
        assertTrue(result.contains("+ parent message"));

        // 3) Child line should start with "|-"
        assertTrue(result.contains("|- child message"));

        // 4) Throwable lines should be prefixed with a tab and "at " (or "... ")
        // We only check that at least one line containing "\tat " appears.
        assertTrue("Throwable stack trace should be printed", result.contains("\tat "));
    }

    /* --------------------------------------------------------------------- *
     * 15. buildStr – status without children and without throwable            *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuildStr_SimpleStatus() {
        SimpleStatus status = new SimpleStatus(Status.INFO, "simple", System.currentTimeMillis());
        StringBuilder sb = new StringBuilder();
        StatusPrinter.buildStr(sb, "", status);
        String out = sb.toString();

        // Prefix for leaf node should be "|-"
        assertTrue(out.contains("|- simple"));
        // No throwable → no "\tat " lines
        assertFalse(out.contains("\tat "));
    }
}
