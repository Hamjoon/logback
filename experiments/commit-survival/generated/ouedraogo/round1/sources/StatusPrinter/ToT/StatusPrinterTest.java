package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.*;
import ch.qos.logback.core.spi.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusPrinterTest {

    /*** --------------------------------------------------------------------
     *  Helper concrete implementations of the library interfaces.
     *  ----------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used in the tests. */
    static class SimpleStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

        private final int level;
        private final String message;
        private final Object origin;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message, Object origin) {
            this(level, message, origin, null);
        }

        SimpleStatus(int level, String message, Object origin, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.origin = origin;
            this.throwable = throwable;
            this.timestamp = System.currentTimeMillis();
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

        @Override public String toString() {
            // mimic the real toString of StatusBase – just return the message.
            return message;
        }
    }

    /** Minimal {@link StatusManager} implementation used in the tests. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        // Unused methods – provide simple stubs.
        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) {}

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation used in the tests. */
    static class SimpleContext implements Context {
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

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public void register(LifeCycle component) {}

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Capture output printed by {@link StatusPrinter}. */
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @Before
    public void setUpStreams() {
        originalOut = System.out;
        StatusPrinter.setPrintStream(new PrintStream(outContent));
    }

    @After
    public void restoreStreams() {
        StatusPrinter.setPrintStream(originalOut);
    }

    /*** --------------------------------------------------------------------
     *  1. setPrintStream – ensure the printer writes to the supplied stream.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetPrintStreamWritesToProvidedStream() {
        SimpleStatus s = new SimpleStatus(SimpleStatus.INFO, "hello world", this);
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(s);
        StatusPrinter.print(sm);
        String printed = outContent.toString().trim();
        assertThat(printed, containsString("hello world"));
    }

    /*** --------------------------------------------------------------------
     *  2. printInCaseOfErrorsOrWarnings – null context validation.
     *  ----------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testPrintInCaseOfErrorsOrWarnings_NullContext() {
        StatusPrinter.printInCaseOfErrorsOrWarnings(null);
    }

    /*** --------------------------------------------------------------------
     *  3. printInCaseOfErrorsOrWarnings – context without a StatusManager.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoStatusManager() {
        Context ctx = new SimpleContext() {
            @Override public StatusManager getStatusManager() { return null; }
        };
        ctx.setName("CtxWithoutSM");
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = outContent.toString();
        assertThat(out, containsString("WARN: Context named \"CtxWithoutSM\" has no status manager"));
    }

    /*** --------------------------------------------------------------------
     *  4. printInCaseOfErrorsOrWarnings – prints when WARN or higher present.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_PrintsWhenWarnOrError() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("WithWarn");
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO, "info msg", this));
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.WARN, "warn msg", this));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = outContent.toString();
        assertThat(out, containsString("warn msg"));
        // info should also be printed because the whole list is printed when threshold met.
        assertThat(out, containsString("info msg"));
    }

    /*** --------------------------------------------------------------------
     *  5. printIfErrorsOccured – null context validation.
     *  ----------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testPrintIfErrorsOccured_NullContext() {
        StatusPrinter.printIfErrorsOccured(null);
    }

    /*** --------------------------------------------------------------------
     *  6. printIfErrorsOccured – no StatusManager.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintIfErrorsOccured_NoStatusManager() {
        Context ctx = new SimpleContext() {
            @Override public StatusManager getStatusManager() { return null; }
        };
        ctx.setName("NoSM");
        StatusPrinter.printIfErrorsOccured(ctx);
        String out = outContent.toString();
        assertThat(out, containsString("WARN: Context named \"NoSM\" has no status manager"));
    }

    /*** --------------------------------------------------------------------
     *  7. printIfErrorsOccured – prints only when highest level is ERROR.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintIfErrorsOccured_PrintsOnlyOnError() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.WARN, "warn only", this));
        // No error yet – nothing should be printed.
        StatusPrinter.printIfErrorsOccured(ctx);
        assertEquals("", outContent.toString().trim());

        // Add an error and invoke again.
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.ERROR, "fatal error", this));
        outContent.reset();
        StatusPrinter.printIfErrorsOccured(ctx);
        String out = outContent.toString();
        assertThat(out, containsString("fatal error"));
        // The warning should also be present because the whole list is printed.
        assertThat(out, containsString("warn only"));
    }

    /*** --------------------------------------------------------------------
     *  8. print(Context) – null validation and delegation.
     *  ----------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testPrintContext_Null() {
        StatusPrinter.print((Context) null);
    }

    @Test
    public void testPrintContext_DelegatesToStatusManager() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(SimpleStatus.INFO, "ctx msg", this));
        StatusPrinter.print(ctx);
        String out = outContent.toString();
        assertThat(out, containsString("ctx msg"));
    }

    /*** --------------------------------------------------------------------
     *  9. print(StatusManager, threshold) – filters by timestamp.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintStatusManager_WithThresholdFiltersOldEntries() throws InterruptedException {
        SimpleStatusManager sm = new SimpleStatusManager();

        // older status (timestamp far in the past)
        SimpleStatus old = new SimpleStatus(SimpleStatus.WARN, "old status", this) {
            @Override public long getTimestamp() { return System.currentTimeMillis() - 10_000L; }
        };
        sm.add(old);

        // recent status
        SimpleStatus recent = new SimpleStatus(SimpleStatus.WARN, "recent status", this);
        sm.add(recent);

        // threshold = now - 5 seconds => only recent should survive
        long threshold = System.currentTimeMillis() - 5_000L;
        outContent.reset();
        StatusPrinter.print(sm, threshold);
        String out = outContent.toString();
        assertThat(out, not(containsString("old status")));
        assertThat(out, containsString("recent status"));
    }

    /*** --------------------------------------------------------------------
     * 10. print(List<Status>) – handles null list gracefully.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintList_NullListDoesNotThrow() {
        // Passing null should not raise NPE and should produce no output.
        StatusPrinter.print((List<Status>) null);
        assertEquals("", outContent.toString().trim());
    }

    /*** --------------------------------------------------------------------
     * 11. buildStr – verifies prefix handling for parent/child and throwable.
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildStr_ChildAndThrowableFormatting() {
        // parent status with a child and a throwable
        Throwable ex = new IllegalArgumentException("bad argument");
        SimpleStatus parent = new SimpleStatus(SimpleStatus.ERROR, "parent error", this, ex);
        SimpleStatus child = new SimpleStatus(SimpleStatus.WARN, "child warning", this);
        parent.add(child);

        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(parent);

        StatusPrinter.print(sm);
        String out = outContent.toString();

        // Verify parent line contains "+ " prefix because it has children
        assertThat(out, containsString("+ parent error"));
        // Verify child line contains "|-" prefix
        assertThat(out, containsString("|- child warning"));
        // Verify throwable lines are prefixed with a tab + "at "
        assertThat(out, containsString("\tat " + ex.getClass().getName() + ": " + ex.getMessage()));
    }

    /*** --------------------------------------------------------------------
     * 12. appendThrowable – ensures lines that start with digits are replaced
     *      with "\t... " (simulating omitted frames). We trigger this by
     *      providing a custom Throwable whose stack trace contains a line that
     *      begins with a digit.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAppendThrowable_DigitLineIsCollapsed() {
        // Create a throwable with a fabricated stack trace line that starts with a digit.
        Throwable t = new Exception("test") {
            @Override public StackTraceElement[] getStackTrace() {
                // First element will be rendered as "0 something"
                return new StackTraceElement[] {
                    new StackTraceElement("FakeClass", "fakeMethod", "FakeFile.java", 42)
                };
            }
        };
        SimpleStatus s = new SimpleStatus(SimpleStatus.ERROR, "error with custom stack", this, t);
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(s);

        StatusPrinter.print(sm);
        String out = outContent.toString();

        // The line that starts with a digit should be collapsed to "... ".
        assertThat(out, containsString("\t... "));
        // Normal stack frames should still be prefixed with "\tat ".
        assertThat(out, not(containsString("\tat 0 ")));
    }

    /*** --------------------------------------------------------------------
     * 13. printInCaseOfErrorsOrWarnings – verify that the method respects the
     *      supplied threshold argument (delegates to print(StatusManager,threshold)).
     *  ----------------------------------------------------------------- */
    @Test
    public void testPrintInCaseOfErrorsOrWarnings_ThresholdPropagation() throws InterruptedException {
        SimpleContext ctx = new SimpleContext();
        // Very old warning (should be filtered out)
        SimpleStatus old = new SimpleStatus(SimpleStatus.WARN, "old warn", this) {
            @Override public long getTimestamp() { return System.currentTimeMillis() - 20_000L; }
        };
        ctx.getStatusManager().add(old);
        // Recent warning (should be printed)
        SimpleStatus recent = new SimpleStatus(SimpleStatus.WARN, "new warn", this);
        ctx.getStatusManager().add(recent);

        // Use a threshold that excludes the old status
        long threshold = System.currentTimeMillis() - 5_000L;
        outContent.reset();
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, threshold);
        String out = outContent.toString();
        assertThat(out, not(containsString("old warn")));
        assertThat(out, containsString("new warn"));
    }

}
