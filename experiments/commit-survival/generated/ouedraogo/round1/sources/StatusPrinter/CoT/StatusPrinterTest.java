package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinterTest {

    /*** ----------------------------------------------------------------------
     *  Helper implementations (light‑weight concrete classes) used only for
     *  testing. They implement the minimal contract required by StatusPrinter.
     * ---------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> list = new ArrayList<>();

        @Override
        public void add(Status status) {
            list.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(list);
        }

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            return true;
        }

        @Override
        public void remove(StatusListener listener) {
            // no‑op for test
        }

        @Override
        public void clear() {
            list.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>();
        }
    }

    private static class SimpleContext implements Context {

        private final String name;
        private final StatusManager statusManager;

        SimpleContext(String name, StatusManager sm) {
            this.name = name;
            this.statusManager = sm;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public String getName() {
            return name;
        }

        // ------------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are supplied with trivial implementations.
        // ------------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /*** ----------------------------------------------------------------------
     *  Capture System.out via StatusPrinter.setPrintStream()
     * ---------------------------------------------------------------------- */
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream testPrintStream = new PrintStream(outContent);

    @Before
    public void setUp() {
        // redirect the static PrintStream used by StatusPrinter
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @After
    public void tearDown() {
        // reset to default System.out to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(System.out);
        outContent.reset();
    }

    /*** ----------------------------------------------------------------------
     *  1.  Public method list (extracted from the source)
     *
     *  public static void setPrintStream(PrintStream printStream)
     *  public static void printInCaseOfErrorsOrWarnings(Context context)
     *  public static void printInCaseOfErrorsOrWarnings(Context context, long threshold)
     *  public static void printIfErrorsOccured(Context context)
     *  public static void print(Context context)
     *  public static void print(Context context, long threshold)
     *  public static void print(StatusManager sm)
     *  public static void print(StatusManager sm, long threshold)
     *  public static void print(List<Status> statusList)
     *  public static void buildStr(StringBuilder sb, String indentation, Status s)
     * ---------------------------------------------------------------------- */

    /*** ----------------------------------------------------------------------
     *  Basic test for setPrintStream – verifies that output is routed to the
     *  supplied PrintStream.
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetPrintStreamRedirectsOutput() {
        List<Status> empty = new ArrayList<>();
        StatusPrinter.print(empty);          // should write an empty line
        assertEquals(System.lineSeparator(), outContent.toString());
    }

    /*** ----------------------------------------------------------------------
     *  printInCaseOfErrorsOrWarnings – normal path (errors present)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        // an error status (level ERROR >= WARN)
        sm.add(new ErrorStatus("boom", this));
        SimpleContext ctx = new SimpleContext("testCtx", sm);

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String output = outContent.toString();

        assertTrue("Output should contain the message we added", output.contains("boom"));
        // timestamp is printed first – we simply ensure something precedes the message
        assertTrue("Output should start with a timestamp (digits and colon)", output.matches("^\\d{2}:\\d{2}:\\d{2},\\d{3} .*"));
    }

    /*** ----------------------------------------------------------------------
     *  printInCaseOfErrorsOrWarnings – context without a StatusManager
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoStatusManager() {
        SimpleContext ctx = new SimpleContext("noSM", null);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String output = outContent.toString().trim();
        assertEquals("WARN: Context named \"noSM\" has no status manager", output);
    }

    /*** ----------------------------------------------------------------------
     *  printInCaseOfErrorsOrWarnings – null context should throw
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testPrintInCaseOfErrorsOrWarnings_NullContext() {
        StatusPrinter.printInCaseOfErrorsOrWarnings((Context) null);
    }

    /*** ----------------------------------------------------------------------
     *  printIfErrorsOccured – prints only when highest level == ERROR
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrintIfErrorsOccured_WithError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new ErrorStatus("critical failure", this));
        SimpleContext ctx = new SimpleContext("errorCtx", sm);

        StatusPrinter.printIfErrorsOccured(ctx);
        String output = outContent.toString();

        assertTrue(output.contains("critical failure"));
    }

    /*** ----------------------------------------------------------------------
     *  printIfErrorsOccured – does NOT print when only WARN is present
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrintIfErrorsOccured_NoError() {
        // Use a generic StatusBase subclass that reports WARN level
        class WarnStatus extends StatusBase {
            WarnStatus(String msg) {
                super(msg, null);
                setLevel(WARN);
            }
        }

        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new WarnStatus("just a warning"));
        SimpleContext ctx = new SimpleContext("warnOnly", sm);

        StatusPrinter.printIfErrorsOccured(ctx);
        assertEquals("", outContent.toString()); // nothing should be printed
    }

    /*** ----------------------------------------------------------------------
     *  printIfErrorsOccured – null context throws
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testPrintIfErrorsOccured_NullContext() {
        StatusPrinter.printIfErrorsOccured((Context) null);
    }

    /*** ----------------------------------------------------------------------
     *  print(Context) – basic delegation to print(StatusManager)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrint_ContextDelegates() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new ErrorStatus("delegated", this));
        SimpleContext ctx = new SimpleContext("delegCtx", sm);

        StatusPrinter.print(ctx);
        String output = outContent.toString();
        assertTrue(output.contains("delegated"));
    }

    /*** ----------------------------------------------------------------------
     *  print(Context, threshold) – filters out statuses older than threshold
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrint_ContextWithThresholdFiltersOldStatuses() throws InterruptedException {
        SimpleStatusManager sm = new SimpleStatusManager();

        // older status (timestamp will be earlier)
        ErrorStatus old = new ErrorStatus("old", this);
        sm.add(old);
        Thread.sleep(10); // ensure a measurable time gap

        // newer status
        ErrorStatus recent = new ErrorStatus("new", this);
        sm.add(recent);

        SimpleContext ctx = new SimpleContext("thresholdCtx", sm);

        // threshold set to the timestamp of the newer status => only "new" should appear
        long threshold = recent.getTimestamp();
        StatusPrinter.print(ctx, threshold);
        String output = outContent.toString();

        assertFalse("Old message must be filtered out", output.contains("old"));
        assertTrue("New message must be present", output.contains("new"));
    }

    /*** ----------------------------------------------------------------------
     *  print(StatusManager) – simple list printing
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrint_StatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new ErrorStatus("smPrint", this));
        StatusPrinter.print(sm);
        assertTrue(outContent.toString().contains("smPrint"));
    }

    /*** ----------------------------------------------------------------------
     *  print(StatusManager, threshold) – same filtering logic as the Context
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrint_StatusManagerWithThreshold() throws InterruptedException {
        SimpleStatusManager sm = new SimpleStatusManager();
        ErrorStatus first = new ErrorStatus("first", this);
        sm.add(first);
        Thread.sleep(5);
        ErrorStatus second = new ErrorStatus("second", this);
        sm.add(second);

        long thresh = second.getTimestamp(); // keep only second
        StatusPrinter.print(sm, thresh);
        String out = outContent.toString();
        assertFalse(out.contains("first"));
        assertTrue(out.contains("second"));
    }

    /*** ----------------------------------------------------------------------
     *  print(List<Status>) – directly prints a supplied list
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrint_List() {
        List<Status> list = new ArrayList<>();
        list.add(new ErrorStatus("listItem", this));
        StatusPrinter.print(list);
        assertTrue(outContent.toString().contains("listItem"));
    }

    /*** ----------------------------------------------------------------------
     *  buildStr – verifies hierarchical formatting and throwable handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildStr_WithChildrenAndThrowable() {
        // parent status
        ErrorStatus parent = new ErrorStatus("parent", this);
        // child status
        ErrorStatus child = new ErrorStatus("child", this);
        parent.add(child);
        // throwable attached to parent
        Exception ex = new IllegalArgumentException("bad argument");
        parent = new ErrorStatus("parent", this, ex); // recreate with throwable
        parent.add(child); // re‑add child after recreation

        StringBuilder sb = new StringBuilder();
        StatusPrinter.buildStr(sb, "", parent);
        String result = sb.toString();

        // The parent line should start with a timestamp and a "+ " prefix
        assertTrue(result.matches("^\\d{2}:\\d{2}:\\d{2},\\d{3} \\+ parent.*\\R"));
        // Child line should start with a timestamp and a "|-" prefix and be indented
        assertTrue(result.contains("|- child"));
        // Throwable stack trace lines should be prefixed by "\tat "
        assertTrue(result.contains("\tat java.lang.IllegalArgumentException: bad argument"));
    }

    /*** ----------------------------------------------------------------------
     *  Edge case – passing a null List to print(List) should not throw
     *  (the method is public; the implementation guards against null inside
     *  buildStrFromStatusList). We invoke via reflection to bypass compile‑time
     *  null‑check.
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrint_NullListDoesNotThrow() throws Exception {
        // Use reflection to call the public overload that accepts a List
        java.lang.reflect.Method m = StatusPrinter.class.getMethod("print", List.class);
        m.invoke(null, (Object) null); // should not throw
        // No output expected
        assertEquals("", outContent.toString());
    }

    /*** ----------------------------------------------------------------------
     *  Edge case – threshold negative value (should behave like zero)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrint_WithNegativeThreshold() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new ErrorStatus("neg", this));
        SimpleContext ctx = new SimpleContext("negCtx", sm);
        StatusPrinter.print(ctx, -1L);
        assertTrue(outContent.toString().contains("neg"));
    }

    /*** ----------------------------------------------------------------------
     *  Edge case – very large threshold that filters everything (no output)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrint_WithHugeThresholdProducesNoOutput() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new ErrorStatus("will disappear", this));
        SimpleContext ctx = new SimpleContext("hugeThresh", sm);
        StatusPrinter.print(ctx, Long.MAX_VALUE);
        assertEquals("", outContent.toString());
    }
}
