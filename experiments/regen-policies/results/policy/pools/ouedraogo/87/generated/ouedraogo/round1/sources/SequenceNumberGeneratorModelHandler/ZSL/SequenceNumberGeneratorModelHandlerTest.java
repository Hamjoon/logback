package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests use lightweight concrete implementations of {@link Context} and {@link StatusManager}
 * that are defined inside this test class.  No mocking frameworks are used – the objects are
 * created directly as required by the production code.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /** Simple {@link StatusManager} that just records the statuses that were added. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override
        public void add(Status status, int i) {
            add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statuses);
        }

        // The remaining methods are not needed for the tests – they are left as no‑ops.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, long timestamp) {}
        @Override public void add(Status status, int i, long timestamp) {}
        @Override public void add(Status status, boolean addOrigin) {}
        @Override public void add(Status status, int i, boolean addOrigin) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        @Override public void remove(Status status) {}
        @Override public void removeAll() {}
        @Override public void reset() {}
        @Override public void add(Status status, boolean addOrigin) {}
    }

    /** Very small {@link Context} implementation – only the methods used by the handler are functional. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private SequenceNumberGenerator sequenceNumberGenerator;
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // The default methods from the interface are left untouched.
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private SequenceNumberGeneratorModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new SequenceNumberGeneratorModelHandler(context);
    }

    /**
     * Helper that injects a class name into a {@link SequenceNumberGeneratorModel}
     * using reflection (the field is defined in the superclass {@code ComponentModel}).
     */
    private void setClassName(SequenceNumberGeneratorModel model, String className) throws Exception {
        // The actual field name in Logback's ComponentModel is "className".
        Field f = model.getClass().getSuperclass().getDeclaredField("className");
        f.setAccessible(true);
        f.set(model, className);
    }

    @Test
    public void testHandleAndPostHandle_successfulInstantiation() throws Exception {
        // Prepare a model that points to the concrete BasicSequenceNumberGenerator class.
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        setClassName(model, BasicSequenceNumberGenerator.class.getName());

        // ---- handle ---------------------------------------------------------
        handler.handle(mic, model);

        // The generator must have been instantiated and pushed onto the MIC stack.
        Object top = mic.peekObject();
        assertNotNull("Object stack should contain the generator", top);
        assertTrue("Pushed object must be a SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);
        SequenceNumberGenerator generator = (SequenceNumberGenerator) top;

        // ---- postHandle -----------------------------------------------------
        handler.postHandle(mic, model);

        // The generator should have been popped from the stack.
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // The context must now hold the same generator instance.
        assertSame("Context must contain the generator set by postHandle",
                generator, context.getSequenceNumberGenerator());
    }

    @Test
    public void testHandle_missingClassName_setsErrorFlag() throws Exception {
        // Model without a className (null) – this should trigger the early‑error path.
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        setClassName(model, null); // explicit null

        // No exception should be thrown; the handler records an error internally.
        handler.handle(mic, model);

        // Nothing should be pushed onto the stack.
        assertTrue("Stack must stay empty when className is missing", mic.isObjectStackEmpty());

        // postHandle must simply return without modifying the context.
        handler.postHandle(mic, model);
        assertNull("Context must not have a SequenceNumberGenerator after error path",
                context.getSequenceNumberGenerator());

        // Verify that a warning status was recorded.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean foundWarn = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Missing className"));
        assertTrue("A warning about missing className should be logged", foundWarn);
    }

    @Test
    public void testHandle_invalidClassName_throwsModelHandlerException() throws Exception {
        // Use a class that does not implement SequenceNumberGenerator (java.lang.String).
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        setClassName(model, "java.lang.String");

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because the class cannot be cast to SequenceNumberGenerator");
        } catch (ModelHandlerException e) {
            // Expected path – verify that the cause is a ClassCastException or similar.
            assertNotNull("Cause of ModelHandlerException must be present", e.getCause());
        }

        // After the exception the stack must be unchanged (still empty).
        assertTrue("Stack must be empty after a failed handle", mic.isObjectStackEmpty());

        // postHandle should be a no‑op because the internal error flag was set.
        handler.postHandle(mic, model);
        assertNull("Context must not contain a SequenceNumberGenerator after failure",
                context.getSequenceNumberGenerator());

        // Verify that an error status was recorded.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean foundError = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Could not create a SequenceNumberGenerator"));
        assertTrue("An error status about the failed instantiation should be logged", foundError);
    }
}
