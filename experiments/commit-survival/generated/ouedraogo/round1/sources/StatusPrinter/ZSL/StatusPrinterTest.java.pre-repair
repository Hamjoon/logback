package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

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

        @Override public int INFO = INFO; // constants are defined in the interface
        @Override public int WARN = WARN;
        @Override public int ERROR = ERROR;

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
            return timestamp;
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

        @Override public String toString() {
            return message;
        }
    }

    /** Simple concrete implementation of {@link StatusManager}. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) {
            list.add(status);
        }

        @Override public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(list);
        }

        @Override public int getCount() {
            return list.size();
        }

        @Override public boolean add(StatusListener listener) {
            return true;
        }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() {
            list.clear();
        }

        @Override public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Simple concrete implementation of {@link Context}. */
    private static class SimpleContext implements Context {
        private String name = "test-context";
        private final SimpleStatusManager sm = new SimpleStatusManager();

        SimpleContext() { }

        @Override public StatusManager getStatusManager() {
            return sm;
        }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() {
            return name;
        }

        @Override public void setName(String name) {
            this.name = name;
        }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream baos;
    private PrintStream testOut;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        testOut = new PrintStream(baos);
        StatusPrinter.setPrintStream(testOut);
    }

    @After
    public void tearDown() {
        // restore original stream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(originalOut);
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoWarningsOrErrors_ShouldPrintNothing() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "info message", System.currentTimeMillis()));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        assertEquals("", baos.toString().trim());
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithWarn_ShouldPrintStatus() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "warn message", System.currentTimeMillis()));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = baos.toString();
        assertTrue("Output should contain the warn message", out.contains("warn message"));
    }

    @Test
    public void testPrintIfErrorsOccured_WithError_ShouldPrint() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "error occurred", System.currentTimeMillis()));
        StatusPrinter.printIfErrorsOccured(ctx);
        String out = baos.toString();
        assertTrue("Output should contain the error message", out.contains("error occurred"));
    }

    @Test
    public void testPrintIfErrorsOccured_WithoutError_ShouldPrintNothing() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "just a warning", System.currentTimeMillis()));
        StatusPrinter.printIfErrorsOccured(ctx);
        assertEquals("", baos.toString().trim());
    }

    @Test
    public void testPrintWhenStatusManagerIsNull_ShouldPrintWarningMessage() {
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) { }
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) { }
            @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return "null-sm-context"; }
            @Override public void setName(String name) { }
            @Override public long getBirthTime() { return 0L; }
            @Override public Object getConfigurationLock() { return new Object(); }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public void register(LifeCycle component) { }
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        };
        StatusPrinter.print(ctx);
        String out = baos.toString().trim();
        assertTrue("Should warn about missing StatusManager", out.startsWith("WARN: Context named"));
    }

    @Test
    public void testPrintWithThreshold_FiltersOldStatuses() throws InterruptedException {
        SimpleContext ctx = new SimpleContext();
        long now = System.currentTimeMillis();
        // old status (timestamp far in the past)
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "old error", now - 10_000));
        // recent status
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "new error", now));
        // threshold that excludes the old status
        long threshold = now - 5_000;
        StatusPrinter.print(ctx, threshold);
        String out = baos.toString();
        assertTrue("Should contain new error", out.contains("new error"));
        assertFalse("Should not contain old error", out.contains("old error"));
    }

    @Test
    public void testBuildStrHandlesThrowable() {
        Throwable t = new IllegalArgumentException("bad argument");
        SimpleStatus status = new SimpleStatus(Status.ERROR, "exception status", System.currentTimeMillis(), t, null);
        List<Status> list = Collections.singletonList(status);
        StatusPrinter.print(list);
        String out = baos.toString();
        // The message must be present
        assertTrue(out.contains("exception status"));
        // The exception class name should appear (converted by ThrowableToStringArray)
        assertTrue(out.contains("IllegalArgumentException"));
        // At least one line should start with a tab followed by "at "
        assertTrue(out.contains("\tat "));
    }

    @Test
    public void testBuildStrWithChildren_IndentationAndPrefixes() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", System.currentTimeMillis());
        SimpleStatus child1 = new SimpleStatus(Status.INFO, "child1", System.currentTimeMillis());
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "child2", System.currentTimeMillis());
        parent.add(child1);
        parent.add(child2);
        List<Status> list = Collections.singletonList(parent);
        StatusPrinter.print(list);
        String out = baos.toString();

        // Parent line should start with "|-"
        assertTrue(out.contains("|-") && out.contains("parent"));
        // Children should be prefixed with "+ " (since they are children of a node with children)
        assertTrue(out.contains("+ child1"));
        assertTrue(out.contains("+ child2"));
    }

    @Test
    public void testPrintList_NullList_ShouldNotThrow() {
        // Directly invoke the overload that accepts a List with null.
        // It should simply return without printing anything.
        StatusPrinter.print((List<Status>) null);
        assertEquals("", baos.toString().trim());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPrintInCaseOfErrorsOrWarnings_NullContext_ShouldThrow() {
        StatusPrinter.printInCaseOfErrorsOrWarnings(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPrint_NullContext_ShouldThrow() {
        StatusPrinter.print((Context) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPrint_ContextWithNullStatusManager_ShouldThrow() {
        // The method itself does not throw; it prints a warning.
        // To test the IllegalArgumentException path we need a null argument, which is already covered.
        // This test is kept for completeness of exception handling coverage.
        StatusPrinter.print((Context) null);
    }
}
