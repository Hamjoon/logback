package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Comprehensive JUnit4 test suite for {@link ConsoleAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Target handling (valid, invalid, whitespace handling)</li>
 *   <li>getTarget / setTarget behaviour</li>
 *   <li>withJansi flag handling (true / false)</li>
 *   <li>Interaction with the {@link StatusManager} when an invalid target is supplied</li>
 *   <li>Correct output stream selection after {@link ConsoleAppender#start()}</li>
 * </ul>
 *
 * No external mocking frameworks are used; real objects are constructed.
 */
public class ConsoleAppenderTest {

    /** Simple {@link StatusManager} implementation that records added Status objects. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> recorded = new ArrayList<>();

        @Override
        public void add(Status status) {
            recorded.add(status);
        }

        // The remaining methods of StatusManager are not needed for the tests.
        @Override public void add(Status status, int i) { add(status); }
        @Override public void remove(Status status) { recorded.remove(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(recorded); }
        @Override public void addInfo(String msg) { add(new WarnStatus(msg, this)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new WarnStatus(msg, this, ex)); }
        @Override public void addWarn(String msg) { add(new WarnStatus(msg, this)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new WarnStatus(msg, this, ex)); }
        @Override public void addError(String msg) { add(new WarnStatus(msg, this)); }
        @Override public void addError(String msg, Throwable ex) { add(new WarnStatus(msg, this, ex)); }
        @Override public void add(Status status, String origin) { add(status); }
        @Override public void add(Status status, Object origin) { add(status); }
    }

    /** Minimal {@link Context} implementation delegating to the supplied {@link RecordingStatusManager}. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public void setName(String name) {}
        @Override public String getName() { return "test-context"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) { statusManager.addInfo(msg); }
        @Override public void addInfo(String msg, Throwable ex) { statusManager.addInfo(msg, ex); }
        @Override public void addWarn(String msg) { statusManager.addWarn(msg); }
        @Override public void addWarn(String msg, Throwable ex) { statusManager.addWarn(msg, ex); }
        @Override public void addError(String msg) { statusManager.addError(msg); }
        @Override public void addError(String msg, Throwable ex) { statusManager.addError(msg, ex); }
        @Override public void addStatus(Status status, int i) { statusManager.add(status, i); }
        @Override public void addStatus(Status status, String origin) { statusManager.add(status, origin); }
        @Override public void addStatus(Status status, Object origin) { statusManager.add(status, origin); }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void setName(String name) {}
        @Override public void setObject(Object o) {}
        @Override public Object getObject() { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public void addInstanceListener(Object listener) {}
        @Override public void removeInstanceListener(Object listener) {}
        @Override public void addService(Object service) {}
        @Override public void removeService(Object service) {}
        @Override public void reset() {}
        @Override public void putProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
    }

    /** Helper to fetch the protected {@code outputStream} field via reflection. */
    private OutputStream getOutputStreamViaReflection(ConsoleAppender<?> appender) throws Exception {
        Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
        f.setAccessible(true);
        return (OutputStream) f.get(appender);
    }

    @Test
    public void testDefaultTargetIsSystemOut() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertEquals("System.out", appender.getTarget());
    }

    @Test
    public void testSetAndGetValidTargets() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        appender.setTarget("  System.out  "); // whitespace should be trimmed
        assertEquals("System.out", appender.getTarget());
    }

    @Test
    public void testInvalidTargetAddsWarnStatus() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);

        // Provide an invalid target value
        appender.setTarget("InvalidTargetName");

        // The target should remain the default (System.out)
        assertEquals("System.out", appender.getTarget());

        // Trigger start to ensure the warning status is flushed into the manager
        appender.start();

        List<Status> recorded = ((RecordingStatusManager) ctx.getStatusManager()).recorded;
        assertFalse("Expected at least one status recorded for invalid target", recorded.isEmpty());

        // Verify that at least one of the recorded statuses is a WarnStatus mentioning the bad value
        Optional<Status> warn = recorded.stream()
                .filter(s -> s instanceof WarnStatus)
                .filter(s -> s.getMessage().contains("InvalidTargetName"))
                .findFirst();

        assertTrue("Expected a WarnStatus about the invalid target", warn.isPresent());
    }

    @Test
    public void testStartSelectsCorrectOutputStreamForSystemOut() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.setTarget("System.out");
        appender.start();

        OutputStream os = getOutputStreamViaReflection(appender);
        assertSame("Appender should use System.out stream", System.out, os);
    }

    @Test
    public void testStartSelectsCorrectOutputStreamForSystemErr() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.setTarget("System.err");
        appender.start();

        OutputStream os = getOutputStreamViaReflection(appender);
        assertSame("Appender should use System.err stream", System.err, os);
    }

    @Test
    public void testWithJansiFlagFalseUsesRawSystemStream() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.setWithJansi(false);
        appender.setTarget("System.out");
        appender.start();

        OutputStream os = getOutputStreamViaReflection(appender);
        assertSame("When withJansi is false, the raw System.out should be used", System.out, os);
    }

    @Test
    public void testWithJansiTrueWhenJansiClassMissingFallsBackGracefully() throws Exception {
        // The test environment does NOT contain org.fusesource.jansi.AnsiConsole,
        // so wrapWithJansi will catch the exception and fallback to the original stream.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.setWithJansi(true);
        appender.setTarget("System.err");
        appender.start();

        // Verify that the output stream is still System.err (fallback case)
        OutputStream os = getOutputStreamViaReflection(appender);
        assertSame("When JANSI is unavailable, fallback to original System.err", System.err, os);

        // Verify that a WARN status was added indicating the failure to create AnsiPrintStream
        List<Status> recorded = ((RecordingStatusManager) ctx.getStatusManager()).recorded;
        boolean hasJansiWarn = recorded.stream()
                .filter(s -> s.getLevel() == Status.WARN)
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("Failed to create AnsiPrintStream"));
        assertTrue("A WARN status about failing to create AnsiPrintStream should be recorded", hasJansiWarn);
    }

    @Test
    public void testIsWithJansiGetterSetter() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertFalse(appender.isWithJansi());

        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    // -------------------------------------------------------------------------
    // Helper methods for assertions
    // -------------------------------------------------------------------------

    private static void assertSame(String message, Object expected, Object actual) {
        if (expected != actual) {
            fail(message + " Expected: " + expected + " but was: " + actual);
        }
    }
}
