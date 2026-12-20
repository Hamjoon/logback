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
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Tests for {@link StatusPrinter}. The tests replace the internal
 * {@link StatusPrinter2} singleton with a test double that records the
 * arguments received by each delegated call.  This allows us to verify that
 * every static method of {@code StatusPrinter} forwards the call correctly,
 * including overloads and the {@code setPrintStream} method.
 *
 * No external library implementations are used – all required
 * {@code Context}, {@code StatusManager} and {@code Status} objects are
 * simple hand‑written stubs.
 */
public class StatusPrinterTest {

    /** Test double that records every method invocation. */
    private static class RecordingStatusPrinter2 extends StatusPrinter2 {
        PrintStream lastPrintStream;
        Context lastContext;
        long lastThreshold;
        StatusManager lastStatusManager;
        List<Status> lastStatusList;
        StringBuilder lastBuilder;
        String lastIndentation;
        Status lastStatus;

        boolean setPrintStreamCalled = false;
        boolean printInCaseCalled = false;
        boolean printIfErrorsCalled = false;
        boolean printContextCalled = false;
        boolean printSMCalled = false;
        boolean printListCalled = false;
        boolean buildStrCalled = false;

        @Override
        public void setPrintStream(PrintStream printStream) {
            setPrintStreamCalled = true;
            this.lastPrintStream = printStream;
        }

        @Override
        public void printInCaseOfErrorsOrWarnings(Context context) {
            printInCaseCalled = true;
            this.lastContext = context;
            this.lastThreshold = 0L;
        }

        @Override
        public void printInCaseOfErrorsOrWarnings(Context context, long threshold) {
            printInCaseCalled = true;
            this.lastContext = context;
            this.lastThreshold = threshold;
        }

        @Override
        public void printIfErrorsOccured(Context context) {
            printIfErrorsCalled = true;
            this.lastContext = context;
        }

        @Override
        public void print(Context context) {
            printContextCalled = true;
            this.lastContext = context;
            this.lastThreshold = 0L;
        }

        @Override
        public void print(Context context, long threshold) {
            printContextCalled = true;
            this.lastContext = context;
            this.lastThreshold = threshold;
        }

        @Override
        public void print(StatusManager sm) {
            printSMCalled = true;
            this.lastStatusManager = sm;
            this.lastThreshold = 0L;
        }

        @Override
        public void print(StatusManager sm, long threshold) {
            printSMCalled = true;
            this.lastStatusManager = sm;
            this.lastThreshold = threshold;
        }

        @Override
        public void print(List<Status> statusList) {
            printListCalled = true;
            this.lastStatusList = statusList;
        }

        @Override
        public void buildStr(StringBuilder sb, String indentation, Status s) {
            buildStrCalled = true;
            this.lastBuilder = sb;
            this.lastIndentation = indentation;
            this.lastStatus = s;
            // simple deterministic implementation for the test
            sb.append(indentation).append(s.getMessage());
        }
    }

    /** Very small {@link Status} implementation used by the tests. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return timestamp; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }

        // constants defined in the interface
        @Override public int INFO = 0;
        @Override public int WARN = 1;
        @Override public int ERROR = 2;
    }

    /** Minimal {@link StatusManager} implementation. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) { }
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Very small {@link Context} implementation – only the methods needed by the
     *  test double are functional. */
    private static class DummyContext implements Context {
        private final SimpleStatusManager sm = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    private RecordingStatusPrinter2 recorder;
    private PrintStream originalOut;

    /** Replace the private singleton with our recorder before each test. */
    @Before
    public void setUp() throws Exception {
        // keep the original System.out so we can restore it later
        originalOut = System.out;

        recorder = new RecordingStatusPrinter2();

        // Use reflection to replace the private static final SINGLETON field
        Field singletonField = StatusPrinter.class.getDeclaredField("SINGLETON");
        singletonField.setAccessible(true);

        // Remove final modifier (works on Java 8 and earlier)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(singletonField, singletonField.getModifiers() & ~Modifier.FINAL);

        // assign our recorder
        singletonField.set(null, recorder);
    }

    /** Restore the original System.out after each test. */
    @After
    public void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    public void testSetPrintStreamDelegates() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        StatusPrinter.setPrintStream(ps);

        assertTrue("setPrintStream should have been called on the recorder", recorder.setPrintStreamCalled);
        assertSame("PrintStream passed to recorder must be the same instance", ps, recorder.lastPrintStream);
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoThreshold() {
        DummyContext ctx = new DummyContext();
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);

        assertTrue("printInCaseOfErrorsOrWarnings should be invoked", recorder.printInCaseCalled);
        assertSame("Context must be passed unchanged", ctx, recorder.lastContext);
        assertEquals("Default threshold must be 0", 0L, recorder.lastThreshold);
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithThreshold() {
        DummyContext ctx = new DummyContext();
        long threshold = 12345L;
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, threshold);

        assertTrue("printInCaseOfErrorsOrWarnings overload should be invoked", recorder.printInCaseCalled);
        assertSame("Context must be passed unchanged", ctx, recorder.lastContext);
        assertEquals("Threshold must be forwarded", threshold, recorder.lastThreshold);
    }

    @Test
    public void testPrintIfErrorsOccured() {
        DummyContext ctx = new DummyContext();
        StatusPrinter.printIfErrorsOccured(ctx);

        assertTrue("printIfErrorsOccured should be invoked", recorder.printIfErrorsCalled);
        assertSame("Context must be passed unchanged", ctx, recorder.lastContext);
    }

    @Test
    public void testPrint_Context_NoThreshold() {
        DummyContext ctx = new DummyContext();
        StatusPrinter.print(ctx);

        assertTrue("print(context) should be invoked", recorder.printContextCalled);
        assertSame("Context must be passed unchanged", ctx, recorder.lastContext);
        assertEquals("Default threshold must be 0", 0L, recorder.lastThreshold);
    }

    @Test
    public void testPrint_Context_WithThreshold() {
        DummyContext ctx = new DummyContext();
        long threshold = 999L;
        StatusPrinter.print(ctx, threshold);

        assertTrue("print(context,threshold) should be invoked", recorder.printContextCalled);
        assertSame("Context must be passed unchanged", ctx, recorder.lastContext);
        assertEquals("Threshold must be forwarded", threshold, recorder.lastThreshold);
    }

    @Test
    public void testPrint_StatusManager_NoThreshold() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusPrinter.print(sm);

        assertTrue("print(StatusManager) should be invoked", recorder.printSMCalled);
        assertSame("StatusManager must be passed unchanged", sm, recorder.lastStatusManager);
        assertEquals("Default threshold must be 0", 0L, recorder.lastThreshold);
    }

    @Test
    public void testPrint_StatusManager_WithThreshold() {
        SimpleStatusManager sm = new SimpleStatusManager();
        long threshold = 42L;
        StatusPrinter.print(sm, threshold);

        assertTrue("print(StatusManager,threshold) should be invoked", recorder.printSMCalled);
        assertSame("StatusManager must be passed unchanged", sm, recorder.lastStatusManager);
        assertEquals("Threshold must be forwarded", threshold, recorder.lastThreshold);
    }

    @Test
    public void testPrint_StatusList() {
        List<Status> list = new ArrayList<>();
        list.add(new SimpleStatus(Status.INFO, "info"));
        list.add(new SimpleStatus(Status.ERROR, "error"));
        StatusPrinter.print(list);

        assertTrue("print(List<Status>) should be invoked", recorder.printListCalled);
        assertSame("The same list instance must be passed", list, recorder.lastStatusList);
    }

    @Test
    public void testBuildStr() {
        StringBuilder sb = new StringBuilder();
        String indentation = ">> ";
        SimpleStatus status = new SimpleStatus(Status.WARN, "warning message");

        StatusPrinter.buildStr(sb, indentation, status);

        assertTrue("buildStr should be invoked", recorder.buildStrCalled);
        assertSame("StringBuilder must be the one passed in", sb, recorder.lastBuilder);
        assertEquals("Indentation must be passed unchanged", indentation, recorder.lastIndentation);
        assertSame("Status must be passed unchanged", status, recorder.lastStatus);
        assertEquals("Resulting string must contain indentation + message",
                indentation + status.getMessage(), sb.toString());
    }

    @Test
    public void testNullContextIsForwarded() {
        // Ensure that passing null does not cause the recorder to throw;
        // the contract of StatusPrinter is to simply forward the call.
        StatusPrinter.printInCaseOfErrorsOrWarnings(null);
        assertTrue("Method must be invoked even with null argument", recorder.printInCaseCalled);
        assertNull("Recorder must have received a null context", recorder.lastContext);
    }

    @Test
    public void testNullStatusManagerIsForwarded() {
        StatusPrinter.print((StatusManager) null);
        assertTrue("Method must be invoked even with null StatusManager", recorder.printSMCalled);
        assertNull("Recorder must have received a null StatusManager", recorder.lastStatusManager);
    }

    @Test
    public void testNullStatusListIsForwarded() {
        StatusPrinter.print((List<Status>) null);
        assertTrue("Method must be invoked even with null List", recorder.printListCalled);
        assertNull("Recorder must have received a null List", recorder.lastStatusList);
    }
}
