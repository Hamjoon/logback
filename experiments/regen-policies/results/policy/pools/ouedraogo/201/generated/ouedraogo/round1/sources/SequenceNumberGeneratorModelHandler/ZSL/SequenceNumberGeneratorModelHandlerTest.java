package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorModelHandlerTest {

    /** Minimal stub for {@link Context}. Only the methods required by the tests are implemented. */
    private static class StubContext implements Context {

        private SequenceNumberGenerator sequenceNumberGenerator;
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
            return null;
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
            return 0L;
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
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
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return sequenceNumberGenerator;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }

        // The remaining methods are not needed for the tests and therefore throw
        // UnsupportedOperationException to make accidental usage obvious.
        @Override public Object getObject(String key, Object defaultValue) { throw new UnsupportedOperationException(); }
        @Override public void putObjectIfAbsent(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public void putObjectIfAbsent(String key, Object value, boolean overwrite) { throw new UnsupportedOperationException(); }
    }

    /** Minimal stub for {@link StatusManager}. It only records the added {@link Status} objects. */
    private static class StubStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        // The rest of the API is not required for the tests.
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.ERROR)); }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void add(Status status) { statusList.add(status); }

        // Helper class to create simple status objects.
        private static class SimpleStatus implements Status {
            private final String message;
            private final Throwable throwable;
            private final int level;

            SimpleStatus(String message, int level) {
                this(message, null, level);
            }

            SimpleStatus(String message, Throwable throwable, int level) {
                this.message = message;
                this.throwable = throwable;
                this.level = level;
            }

            @Override public String getMessage() { return message; }
            @Override public Throwable getThrowable() { return throwable; }
            @Override public int getLevel() { return level; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
        }
    }

    private StubContext context;
    private ModelInterpretationContext mic;
    private SequenceNumberGeneratorModelHandler handler;

    @Before
    public void setUp() {
        context = new StubContext();
        mic = new ModelInterpretationContext(context);
        handler = new SequenceNumberGeneratorModelHandler(context);
    }

    /**
     * Happy‑path test: a valid class name is supplied, the generator is instantiated,
     * pushed on the MIC stack and finally registered with the Context.
     */
    @Test
    public void testHandleAndPostHandleWithValidGenerator() throws Exception {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName(BasicSequenceNumberGenerator.class.getName());

        // ---- handle ---------------------------------------------------------
        handler.handle(mic, model);

        // The generator must have been instantiated and pushed onto the MIC stack.
        Object top = mic.peekObject();
        assertNotNull("Object stack should contain the generator", top);
        assertTrue("Pushed object must be a SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);
        assertTrue("It must be an instance of BasicSequenceNumberGenerator",
                top instanceof BasicSequenceNumberGenerator);

        // ---- postHandle -----------------------------------------------------
        handler.postHandle(mic, model);

        // After postHandle the stack must be empty.
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // The generator must be registered in the Context.
        SequenceNumberGenerator registered = context.getSequenceNumberGenerator();
        assertNotNull("Context should contain a registered generator", registered);
        assertSame("Registered generator must be the same instance that was created",
                top, registered);
    }

    /**
     * When the model does not contain a class name the handler marks an error
     * and does not push anything onto the stack. postHandle must simply return
     * without registering anything.
     */
    @Test
    public void testHandleWithMissingClassName() throws Exception {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName(""); // empty string triggers the missing‑className path

        handler.handle(mic, model);

        // No object should have been pushed.
        assertTrue("Object stack must stay empty when className is missing", mic.isObjectStackEmpty());

        // postHandle must not change the context.
        handler.postHandle(mic, model);
        assertNull("No generator should be registered in the context", context.getSequenceNumberGenerator());

        // Verify that a warning status was recorded.
        assertTrue("A warning should have been added for missing className",
                context.getStatusManager().getCopyOfStatusList().stream()
                        .anyMatch(s -> s.getLevel() == Status.WARN));
    }

    /**
     * Supplying a class name that cannot be instantiated (either because the class
     * does not exist or does not implement {@link SequenceNumberGenerator})
     * must cause a {@link ModelHandlerException} and leave the handler in an
     * error state.
     */
    @Test
    public void testHandleWithInvalidClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // java.lang.String does exist but does NOT implement SequenceNumberGenerator.
        model.setClassName(String.class.getName());

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because the class does not implement SequenceNumberGenerator");
        } catch (ModelHandlerException e) {
            // expected path
        }

        // Because handle failed, nothing should be on the stack.
        assertTrue("Object stack must be empty after a failed handle", mic.isObjectStackEmpty());

        // postHandle should simply return (no registration).
        try {
            handler.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle must not throw when the handler is in error state");
        }

        assertNull("Context must not contain a generator after failure", context.getSequenceNumberGenerator());

        // An error status should have been recorded.
        assertTrue("An error status should have been added for the instantiation failure",
                context.getStatusManager().getCopyOfStatusList().stream()
                        .anyMatch(s -> s.getLevel() == Status.ERROR));
    }
}
