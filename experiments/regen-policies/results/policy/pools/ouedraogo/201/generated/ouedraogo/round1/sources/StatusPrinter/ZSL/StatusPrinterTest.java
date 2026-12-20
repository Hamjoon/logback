package ch.qos.logback.core.util;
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
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinterTest {

    /** a test‑double that records every call made to the real {@link StatusPrinter2} */
    private static class RecordingStatusPrinter2 extends StatusPrinter2 {
        PrintStream recordedPrintStream;
        Context recordedContext;
        long recordedThreshold = Long.MIN_VALUE; // sentinel
        StatusManager recordedStatusManager;
        List<Status> recordedStatusList;
        StringBuilder recordedSb;
        String recordedIndentation;
        Status recordedStatus;

        @Override
        public void setPrintStream(PrintStream printStream) {
            this.recordedPrintStream = printStream;
        }

        @Override
        public void printInCaseOfErrorsOrWarnings(Context context) {
            this.recordedContext = context;
            this.recordedThreshold = -1L;
        }

        @Override
        public void printInCaseOfErrorsOrWarnings(Context context, long threshold) {
            this.recordedContext = context;
            this.recordedThreshold = threshold;
        }

        @Override
        public void printIfErrorsOccured(Context context) {
            this.recordedContext = context;
        }

        @Override
        public void print(Context context) {
            this.recordedContext = context;
            this.recordedThreshold = -1L;
        }

        @Override
        public void print(Context context, long threshold) {
            this.recordedContext = context;
            this.recordedThreshold = threshold;
        }

        @Override
        public void print(StatusManager sm) {
            this.recordedStatusManager = sm;
            this.recordedThreshold = -1L;
        }

        @Override
        public void print(StatusManager sm, long threshold) {
            this.recordedStatusManager = sm;
            this.recordedThreshold = threshold;
        }

        @Override
        public void print(List<Status> statusList) {
            this.recordedStatusList = statusList;
        }

        @Override
        public void buildStr(StringBuilder sb, String indentation, Status s) {
            this.recordedSb = sb;
            this.recordedIndentation = indentation;
            this.recordedStatus = s;
        }

        /** reset all recorded fields – convenient for isolated tests */
        void reset() {
            recordedPrintStream = null;
            recordedContext = null;
            recordedThreshold = Long.MIN_VALUE;
            recordedStatusManager = null;
            recordedStatusList = null;
            recordedSb = null;
            recordedIndentation = null;
            recordedStatus = null;
        }
    }

    /** a very small {@link Context} stub – only needed because the static methods accept a Context */
    private static class DummyContext implements Context {
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** a minimal {@link Status} implementation – sufficient because the test double does not inspect it */
    private static class DummyStatus implements Status {
        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return "dummy"; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    private RecordingStatusPrinter2 recordingSingleton;
    private Field singletonField;
    private StatusPrinter2 originalSingleton;

    @Before
    public void setUp() throws Exception {
        // obtain the private static final SINGLETON field
        singletonField = StatusPrinter.class.getDeclaredField("SINGLETON");
        singletonField.setAccessible(true);

        // store original instance to restore later
        originalSingleton = (StatusPrinter2) singletonField.get(null);

        // install our recording double
        recordingSingleton = new RecordingStatusPrinter2();
        // remove final modifier (required for Java < 12)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(singletonField, singletonField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        singletonField.set(null, recordingSingleton);
    }

    @After
    public void tearDown() throws Exception {
        // restore the original singleton so other tests are not polluted
        singletonField.set(null, originalSingleton);
    }

    @Test
    public void testSetPrintStreamDelegates() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        StatusPrinter.setPrintStream(ps);
        assertSame("PrintStream should be delegated to the singleton", ps, recordingSingleton.recordedPrintStream);
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoThreshold() {
        DummyContext ctx = new DummyContext();
        recordingSingleton.reset();

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        assertSame("Context should be passed through", ctx, recordingSingleton.recordedContext);
        assertEquals("Threshold should be sentinel (-1) for the overload without threshold",
                -1L, recordingSingleton.recordedThreshold);
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithThreshold() {
        DummyContext ctx = new DummyContext();
        long threshold = 12345L;
        recordingSingleton.reset();

        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, threshold);
        assertSame("Context should be passed through", ctx, recordingSingleton.recordedContext);
        assertEquals("Threshold should be recorded correctly", threshold, recordingSingleton.recordedThreshold);
    }

    @Test
    public void testPrintIfErrorsOccured() {
        DummyContext ctx = new DummyContext();
        recordingSingleton.reset();

        StatusPrinter.printIfErrorsOccured(ctx);
        assertSame("Context should be passed to singleton", ctx, recordingSingleton.recordedContext);
    }

    @Test
    public void testPrint_Context_NoThreshold() {
        DummyContext ctx = new DummyContext();
        recordingSingleton.reset();

        StatusPrinter.print(ctx);
        assertSame("Context should be recorded", ctx, recordingSingleton.recordedContext);
        assertEquals("Threshold sentinel for no‑threshold overload", -1L, recordingSingleton.recordedThreshold);
    }

    @Test
    public void testPrint_Context_WithThreshold() {
        DummyContext ctx = new DummyContext();
        long threshold = 999L;
        recordingSingleton.reset();

        StatusPrinter.print(ctx, threshold);
        assertSame("Context should be recorded", ctx, recordingSingleton.recordedContext);
        assertEquals("Threshold should be recorded", threshold, recordingSingleton.recordedThreshold);
    }

    @Test
    public void testPrint_StatusManager_NoThreshold() {
        StatusManager sm = new StatusManager() {
            @Override public void add(Status status) { }
            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
            @Override public int getCount() { return 0; }
            @Override public boolean add(StatusListener listener) { return false; }
            @Override public void remove(StatusListener listener) { }
            @Override public void clear() { }
            @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        };
        recordingSingleton.reset();

        StatusPrinter.print(sm);
        assertSame("StatusManager should be recorded", sm, recordingSingleton.recordedStatusManager);
        assertEquals("Threshold sentinel for no‑threshold overload", -1L, recordingSingleton.recordedThreshold);
    }

    @Test
    public void testPrint_StatusManager_WithThreshold() {
        StatusManager sm = new StatusManager() {
            @Override public void add(Status status) { }
            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
            @Override public int getCount() { return 0; }
            @Override public boolean add(StatusListener listener) { return false; }
            @Override public void remove(StatusListener listener) { }
            @Override public void clear() { }
            @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        };
        long threshold = 777L;
        recordingSingleton.reset();

        StatusPrinter.print(sm, threshold);
        assertSame("StatusManager should be recorded", sm, recordingSingleton.recordedStatusManager);
        assertEquals("Threshold should be recorded", threshold, recordingSingleton.recordedThreshold);
    }

    @Test
    public void testPrint_StatusList() {
        List<Status> list = Collections.singletonList(new DummyStatus());
        recordingSingleton.reset();

        StatusPrinter.print(list);
        assertSame("Status list should be recorded", list, recordingSingleton.recordedStatusList);
    }

    @Test
    public void testBuildStrDelegates() {
        StringBuilder sb = new StringBuilder();
        String indentation = "  ";
        Status status = new DummyStatus();

        recordingSingleton.reset();
        StatusPrinter.buildStr(sb, indentation, status);

        assertSame("StringBuilder should be recorded", sb, recordingSingleton.recordedSb);
        assertEquals("Indentation should be recorded", indentation, recordingSingleton.recordedIndentation);
        assertSame("Status should be recorded", status, recordingSingleton.recordedStatus);
    }
}
