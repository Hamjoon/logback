package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class DynamicConverterTest {

    /**
     * A minimal concrete implementation of the abstract {@link DynamicConverter}
     * so that we can instantiate it in tests.
     */
    private static class SimpleDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            // simple echo conversion
            return event;
        }
    }

    /**
     * Simple {@link Context} implementation that only supports the methods
     * required by the tests (set/get context). All other methods throw
     * {@link UnsupportedOperationException} because they are not needed.
     */
    private static class SimpleContext implements Context {

        private Object declaredOrigin;
        private String name;

        @Override
        public StatusManager getStatusManager() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getObject(String key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putObject(String key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getProperty(String key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putProperty(String key, String value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.Map<String, String> getCopyOfPropertyMap() {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ExecutorService getExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void register(LifeCycle component) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            throw new UnsupportedOperationException();
        }

        // Helper to satisfy the protected getDeclaredOrigin() used by ContextAwareBase
        @Override
        public Object getDeclaredOrigin() {
            return declaredOrigin;
        }

        public void setDeclaredOrigin(Object origin) {
            this.declaredOrigin = origin;
        }
    }

    /**
     * Simple {@link Status} implementation used to verify that the
     * {@code addStatus} delegation works.
     */
    private static class SimpleStatus implements Status {

        private final String message;
        private final Throwable throwable;
        private final int level;

        SimpleStatus(String message, int level, Throwable throwable) {
            this.message = message;
            this.level = level;
            this.throwable = throwable;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            return level;
        }

        @Override
        public Object getOrigin() {
            return null;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return throwable;
        }

        @Override
        public Long getDate() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public void add(Status child) {
            // no‑op
        }

        @Override
        public boolean remove(Status child) {
            return false;
        }

        @Override
        public java.util.Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }
    }

    /**
     * A {@link ContextAwareBase} subclass that records the arguments of the
     * various {@code add...} methods so that the test can assert correct
     * delegation.
     */
    private static class RecordingContextAwareBase extends ContextAwareBase {

        String lastInfoMsg;
        Throwable lastInfoThrowable;

        String lastWarnMsg;
        Throwable lastWarnThrowable;

        String lastErrorMsg;
        Throwable lastErrorThrowable;

        Status lastStatus;

        RecordingContextAwareBase(ContextAware declaredOrigin) {
            super(declaredOrigin);
        }

        @Override
        public void addInfo(String msg) {
            this.lastInfoMsg = msg;
            this.lastInfoThrowable = null;
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            this.lastInfoMsg = msg;
            this.lastInfoThrowable = ex;
        }

        @Override
        public void addWarn(String msg) {
            this.lastWarnMsg = msg;
            this.lastWarnThrowable = null;
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            this.lastWarnMsg = msg;
            this.lastWarnThrowable = ex;
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMsg = msg;
            this.lastErrorThrowable = null;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMsg = msg;
            this.lastErrorThrowable = ex;
        }

        @Override
        public void addStatus(Status status) {
            this.lastStatus = status;
        }
    }

    /* ----------------------------------------------------------------------
     *  1.  Public lifecycle methods: start, stop, isStarted
     * ---------------------------------------------------------------------- */
    @Test
    public void testLifecycleStartStop() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();

        assertFalse("Converter should be stopped initially", converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /* ----------------------------------------------------------------------
     *  2.  Option handling: setOptionList, getFirstOption, getOptionList
     * ---------------------------------------------------------------------- */
    @Test
    public void testOptionListNullAndEmpty() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();

        // case: optionList never set (null)
        assertNull("First option should be null when option list is null", converter.getFirstOption());

        // case: explicitly set to null
        converter.setOptionList(null);
        assertNull("First option should be null when option list is explicitly null", converter.getFirstOption());

        // case: empty list
        converter.setOptionList(new ArrayList<String>());
        assertNull("First option should be null for an empty option list", converter.getFirstOption());
    }

    @Test
    public void testOptionListWithValues() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();

        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");

        converter.setOptionList(options);

        assertSame("getOptionList should return the exact list that was set", options, converter.getOptionList());
        assertEquals("getFirstOption should return the first element", "firstOption", converter.getFirstOption());
    }

    /* ----------------------------------------------------------------------
     *  3.  Context handling: setContext / getContext
     * ---------------------------------------------------------------------- */
    @Test
    public void testContextPropagation() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();
        SimpleContext ctx = new SimpleContext();

        converter.setContext(ctx);
        assertSame("getContext should return the context that was set", ctx, converter.getContext());
    }

    /* ----------------------------------------------------------------------
     *  4.  Delegation to ContextAwareBase – addInfo / addWarn / addError / addStatus
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddInfoDelegation() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();
        RecordingContextAwareBase recorder = new RecordingContextAwareBase(converter);
        // replace the default ContextAwareBase with our recorder (package‑private field)
        converter.cab = recorder;

        // simple message
        converter.addInfo("simple info");
        assertEquals("simple info", recorder.lastInfoMsg);
        assertNull(recorder.lastInfoThrowable);

        // message with throwable
        RuntimeException ex = new RuntimeException("boom");
        converter.addInfo("info with exception", ex);
        assertEquals("info with exception", recorder.lastInfoMsg);
        assertSame(ex, recorder.lastInfoThrowable);
    }

    @Test
    public void testAddWarnDelegation() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();
        RecordingContextAwareBase recorder = new RecordingContextAwareBase(converter);
        converter.cab = recorder;

        // simple warning
        converter.addWarn("simple warn");
        assertEquals("simple warn", recorder.lastWarnMsg);
        assertNull(recorder.lastWarnThrowable);

        // warning with throwable
        IllegalArgumentException iae = new IllegalArgumentException("bad arg");
        converter.addWarn("warn with exception", iae);
        assertEquals("warn with exception", recorder.lastWarnMsg);
        assertSame(iae, recorder.lastWarnThrowable);
    }

    @Test
    public void testAddErrorDelegation() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();
        RecordingContextAwareBase recorder = new RecordingContextAwareBase(converter);
        converter.cab = recorder;

        // simple error
        converter.addError("simple error");
        assertEquals("simple error", recorder.lastErrorMsg);
        assertNull(recorder.lastErrorThrowable);

        // error with throwable
        NullPointerException npe = new NullPointerException("null");
        converter.addError("error with exception", npe);
        assertEquals("error with exception", recorder.lastErrorMsg);
        assertSame(npe, recorder.lastErrorThrowable);
    }

    @Test
    public void testAddStatusDelegation() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();
        RecordingContextAwareBase recorder = new RecordingContextAwareBase(converter);
        converter.cab = recorder;

        SimpleStatus status = new SimpleStatus("status message", 0, null);
        converter.addStatus(status);

        assertSame("addStatus should delegate the exact Status instance", status, recorder.lastStatus);
    }

    /* ----------------------------------------------------------------------
     *  5.  Edge cases for null arguments in the delegation methods
     * ---------------------------------------------------------------------- */
    @Test
    public void testDelegationWithNullArguments() {
        SimpleDynamicConverter converter = new SimpleDynamicConverter();
        RecordingContextAwareBase recorder = new RecordingContextAwareBase(converter);
        converter.cab = recorder;

        // Null message strings
        converter.addInfo(null);
        assertNull(recorder.lastInfoMsg);
        assertNull(recorder.lastInfoThrowable);

        converter.addWarn(null, null);
        assertNull(recorder.lastWarnMsg);
        assertNull(recorder.lastWarnThrowable);

        converter.addError(null, null);
        assertNull(recorder.lastErrorMsg);
        assertNull(recorder.lastErrorThrowable);
    }
}
