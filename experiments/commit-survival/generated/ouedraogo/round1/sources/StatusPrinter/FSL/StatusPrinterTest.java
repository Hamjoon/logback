package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

import static org.junit.Assert.*;

public class StatusPrinterTest {

    private PrintStream originalPrintStream;
    private ByteArrayOutputStream baos;

    @Before
    public void setUp() {
        originalPrintStream = System.out;
        baos = new ByteArrayOutputStream();
        StatusPrinter.setPrintStream(new PrintStream(baos));
    }

    @After
    public void tearDown() {
        // restore original System.out
        StatusPrinter.setPrintStream(originalPrintStream);
    }

    /**
     * Minimal concrete {@link Context} used only for the tests in this class.
     */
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

        // -----------------------------------------------------------------
        // The remaining methods of the Context interface are not needed for the
        // behaviour we want to test.  They are implemented as no‑ops or simple
        // stubs.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Very small in‑memory {@link StatusManager} implementation sufficient for the
     * unit tests.  It stores the added {@link Status} objects in a list.
     */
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

    /**
     * Helper subclass that represents an INFO level {@link Status}.  The
     * {@link StatusBase} class already implements most of the contract; we only
     * need to expose a constructor that lets us set the level.
     */
    private static class InfoStatus extends StatusBase {
        InfoStatus(String msg, Object origin) {
            super(msg, origin);
        }

        @Override public int getLevel() { return Status.INFO; }
        @Override public int getEffectiveLevel() { return Status.INFO; }
    }

    // -----------------------------------------------------------------
    //  Tests for the public entry points that accept a Context
    // -----------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testPrintInCaseOfErrorsOrWarnings_NullContext_Throws() {
        StatusPrinter.printInCaseOfErrorsOrWarnings(null);
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoStatusManager_Warns() {
        SimpleContext ctx = new SimpleContext("testCtx", null);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = baos.toString().trim();
        assertTrue("Output should contain a warning about missing StatusManager",
                out.startsWith("WARN: Context named \"testCtx\" has no status manager"));
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithErrorStatus_Prints() {
        SimpleStatusManager sm = new SimpleStatusManager();
        ErrorStatus error = new ErrorStatus("boom!", this);
        sm.add(error);

        SimpleContext ctx = new SimpleContext("ctxWithError", sm);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);

        String out = baos.toString();
        // The output must contain the message we added and a timestamp.
        assertTrue(out.contains("boom!"));
        // The timestamp format is HH:mm:ss,SSS – we only check that a colon appears.
        assertTrue(out.matches("(?s).*\\d{2}:\\d{2}:\\d{2},\\d{3}.*"));
    }

    @Test
    public void testPrintIfErrorsOccured_OnlyInfo_NoOutput() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new InfoStatus("just info", this));

        SimpleContext ctx = new SimpleContext("infoOnly", sm);
        StatusPrinter.printIfErrorsOccured(ctx);

        assertEquals("No output expected when there are only INFO level statuses",
                "", baos.toString());
    }

    @Test
    public void testPrintIfErrorsOccured_WithError_Prints() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new ErrorStatus("serious problem", this));

        SimpleContext ctx = new SimpleContext("errorCtx", sm);
        StatusPrinter.printIfErrorsOccured(ctx);

        String out = baos.toString();
        assertTrue(out.contains("serious problem"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPrint_ContextNull_Throws() {
        StatusPrinter.print((Context) null);
    }

    @Test
    public void testPrint_ContextWithNoStatusManager_PrintsWarning() {
        SimpleContext ctx = new SimpleContext("noSM", null);
        StatusPrinter.print(ctx);
        String out = baos.toString().trim();
        assertTrue(out.startsWith("WARN: Context named \"noSM\" has no status manager"));
    }

    // -----------------------------------------------------------------
    //  Tests for the List‑based printing utilities (no Context needed)
    // -----------------------------------------------------------------

    @Test
    public void testPrint_ListWithSingleErrorStatus_PrintsMessage() {
        List<Status> list = Collections.singletonList(new ErrorStatus("single error", this));
        StatusPrinter.print(list);
        String out = baos.toString();
        assertTrue(out.contains("single error"));
    }

    @Test
    public void testBuildStr_WithChildrenAndThrowable_ProducesCorrectIndentation() {
        // parent status
        ErrorStatus parent = new ErrorStatus("parent", this);
        // child status with a throwable
        ErrorStatus child = new ErrorStatus("child", this, new RuntimeException("boom"));
        parent.add(child); // establish hierarchy

        List<Status> list = Collections.singletonList(parent);
        StatusPrinter.print(list);
        String out = baos.toString();

        // The parent line must start with "+ " (has children)
        assertTrue("Parent line should contain '+ ' prefix", out.matches("(?s).*\\+ parent.*"));
        // The child line must be indented and start with "|-"
        assertTrue("Child line should contain '|- child' with indentation", out.matches("(?s).*\\s+\\|- child.*"));
        // Throwable lines are prefixed with a tab and 'at '
        assertThat(out, Matchers.containsString("\tat "));
    }

    @Test
    public void testAppendThrowable_IgnoresCausedByLines() {
        // Create a throwable whose stack trace contains a line that starts with
        // the constant CoreConstants.CAUSED_BY (i.e. "Caused by").
        Exception cause = new Exception("root cause");
        Exception wrapper = new Exception("wrapper", cause);
        ErrorStatus status = new ErrorStatus("with throwable", this, wrapper);

        List<Status> list = Collections.singletonList(status);
        StatusPrinter.print(list);
        String out = baos.toString();

        // The output should contain the wrapper exception line and the
        // underlying cause line, but the "Caused by" line must be omitted.
        // The conversion routine keeps the line but the printer skips the
        // prefix – we verify that the line exists but does not start with the
        // constant.
        String[] lines = out.split(CoreConstants.LINE_SEPARATOR);
        boolean causedBySeen = false;
        for (String line : lines) {
            if (line.trim().startsWith(CoreConstants.CAUSED_BY)) {
                causedBySeen = true;
                break;
            }
        }
        assertFalse("Lines that start with 'Caused by' must be omitted", causedBySeen);
    }

    // -----------------------------------------------------------------
    //  Tests for the low‑level helper appendThrowable (digit handling)
    // -----------------------------------------------------------------

    @Test
    public void testAppendThrowable_DigitLineIsRenderedWithEllipsis() {
        // We fabricate a throwable whose stack trace contains a synthetic line
        // that begins with a digit.  The easiest way is to create a custom
        // Throwable and then replace its stack trace with a synthetic one.
        Throwable t = new Throwable("dummy");
        StackTraceElement digitElement = new StackTraceElement("DummyClass", "dummyMethod", "DummyFile.java", 42);
        // The toString of a StackTraceElement does not start with a digit, so we
        // need to cheat by using the ThrowableToStringArray utility directly.
        // Instead we construct a fake Throwable subclass that overrides the
        // conversion method via a static mock – but mocking static methods is
        // forbidden.  Therefore we test the behaviour indirectly: the
        // implementation checks Character.isDigit on the first character of each
        // line; a line such as "3 common frames omitted" is produced by the JDK
        // when a stack trace is truncated.  We can simulate this by creating a
        // suppressed exception with a crafted message that begins with a digit.
        Exception ex = new Exception("3 common frames omitted");
        ErrorStatus status = new ErrorStatus("with digit line", this, ex);
        List<Status> list = Collections.singletonList(status);
        StatusPrinter.print(list);
        String out = baos.toString();

        // Verify that a line containing "... " appears (the implementation adds
        // a tab, three dots and a space before the original line).
        assertThat(out, Matchers.containsString("\t... 3 common frames omitted"));
    }
}
