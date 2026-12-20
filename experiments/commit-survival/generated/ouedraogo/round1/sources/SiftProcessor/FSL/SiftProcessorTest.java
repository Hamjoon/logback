package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class SiftProcessorTest {

    /**
     * A very small stub implementation of {@link Context}.  Only the methods that are
     * required for the construction of {@link ModelInterpretationContext} and the
     * inheritance chain of {@link SiftProcessor} are implemented.  All other methods
     * return harmless defaults.
     */
    private static class StubContext implements Context {

        private final StubStatusManager statusManager = new StubStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "stub";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Minimal {@link StatusManager} stub – it only records the messages that are
     * added via {@code add} so that the test can verify that the base class does
     * not throw an exception when {@code addError} is invoked indirectly.
     */
    private static class StubStatusManager implements StatusManager {

        private final java.util.List<Status> statuses = new java.util.ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The real interface defines many more methods.  For the purpose of this
        // test we provide empty implementations for the remaining ones.
        @Override public int getCount() { return statuses.size(); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(statuses); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, String origin) {}
        @Override public void add(Status status, int level) {}
        @Override public void add(Status status, String origin, int level) {}
        @Override public void add(Status status, boolean addOrigin) {}
        @Override public void addOnConsoleListener(ch.qos.logback.core.status.OnConsoleStatusListener listener) {}
        @Override public void removeOnConsoleListener(ch.qos.logback.core.status.OnConsoleStatusListener listener) {}
        @Override public java.util.List<ch.qos.logback.core.status.OnConsoleStatusListener> getOnConsoleListenerList() { return Collections.emptyList(); }
        @Override public void addListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public java.util.List<ch.qos.logback.core.status.StatusListener> getCopyOfListenerList() { return Collections.emptyList(); }
        @Override public void reset() {}
    }

    /**
     * Verify that the constructor correctly stores the {@link ModelInterpretationContext}
     * instance and that the inherited {@link ch.qos.logback.core.spi.ContextAware#getContext()}
     * returns the same {@link Context} that was supplied to the {@link ModelInterpretationContext}.
     */
    @Test
    public void testConstructorInitialisation() {
        // Arrange
        StubContext stubContext = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(stubContext);
        // Act
        SiftProcessor<Object> siftProcessor = new SiftProcessor<>(stubContext, mic);
        // Assert
        assertSame("getModelInterpretationContext should return the same instance passed to the constructor",
                mic, siftProcessor.getModelInterpretationContext());

        assertSame("Inherited getContext() should return the Context supplied to ModelInterpretationContext",
                stubContext, siftProcessor.getContext());
    }

    /**
     * Ensure that the {@code getModelInterpretationContext()} method does not create a new
     * instance on each call.  The same reference should be returned every time.
     */
    @Test
    public void testGetModelInterpretationContextIsIdempotent() {
        // Arrange
        StubContext stubContext = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(stubContext);
        SiftProcessor<String> siftProcessor = new SiftProcessor<>(stubContext, mic);

        // Act & Assert
        ModelInterpretationContext firstCall = siftProcessor.getModelInterpretationContext();
        ModelInterpretationContext secondCall = siftProcessor.getModelInterpretationContext();

        assertSame("Multiple calls to getModelInterpretationContext must return the same object",
                firstCall, secondCall);
    }

    /**
     * The class does not expose any public behaviour beyond the constructor and the
     * package‑private accessor.  This test confirms that passing {@code null} for the
     * {@link Context} or the {@link ModelInterpretationContext} results in a
     * {@link NullPointerException}.  The original class does not guard against nulls,
     * so the exception is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullContext() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new StubContext());
        // This should throw NPE because the super constructor receives mic.getContext()
        new SiftProcessor<>(null, mic);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullMic() {
        StubContext stubContext = new StubContext();
        // This should throw NPE when the super constructor tries to call mic.getContext()
        new SiftProcessor<>(stubContext, null);
    }
}
