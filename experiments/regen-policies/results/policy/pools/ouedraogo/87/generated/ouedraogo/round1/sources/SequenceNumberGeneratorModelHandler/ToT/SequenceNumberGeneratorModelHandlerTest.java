package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModelHandler}.
 *
 * <p>All tests use only the public API that appears in the supplied source
 * snippets – no external mocking frameworks are used.  Simple concrete
 * implementations for {@link Context} and {@link StatusManager} are provided
 * inside the test class to capture side‑effects such as the registration of the
 * {@link SequenceNumberGenerator} with the {@link Context}.</p>
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /** Simple mutable {@link Context} implementation used by the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private SequenceNumberGenerator seqGen;

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return seqGen; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { this.seqGen = sequenceNumberGenerator; }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        // The remaining PropertyContainer methods are not needed for the tests.
        @Override public String getProperty(String key, String defaultValue) { return defaultValue; }
    }

    /** Very small {@link StatusManager} that just records the messages received. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        void addMessage(String msg) { messages.add(msg); }

        // The real StatusManager API has many methods – we only need a subset for compilation.
        @Override public void add(Status status) { addMessage(status.getMessage()); }
        @Override public void addInfo(String msg) { addMessage("[INFO] " + msg); }
        @Override public void addInfo(String msg, Throwable ex) { addMessage("[INFO] " + msg + " – " + ex); }
        @Override public void addWarn(String msg) { addMessage("[WARN] " + msg); }
        @Override public void addWarn(String msg, Throwable ex) { addMessage("[WARN] " + msg + " – " + ex); }
        @Override public void addError(String msg) { addMessage("[ERROR] " + msg); }
        @Override public void addError(String msg, Throwable ex) { addMessage("[ERROR] " + msg + " – " + ex); }
        // The rest of the interface methods are no‑ops for this test.
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int filterMask) { return Collections.emptyList(); }
        @Override public boolean contains(Status status) { return false; }
        @Override public void addListener(StatusListener listener) { }
        @Override public void removeListener(StatusListener listener) { }
        @Override public void clear() { messages.clear(); }
    }

    /** Concrete {@link SequenceNumberGeneratorModel} that returns a configurable class name. */
    private static class TestSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        private final String className;

        TestSequenceNumberGeneratorModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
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
     * Happy‑path test: a valid class name results in a {@link BasicSequenceNumberGenerator}
     * being instantiated, pushed onto the MIC stack and later registered with the context.
     */
    @Test
    public void testHandleWithValidClassName() throws Exception {
        // BasicSequenceNumberGenerator is a concrete implementation of SequenceNumberGenerator.
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        Model model = new TestSequenceNumberGeneratorModel(fqcn);

        handler.handle(mic, model);

        // The generator must be on top of the MIC object stack.
        Object top = mic.peekObject();
        assertTrue("Object on stack should be a SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);
        assertTrue("It should be an instance of BasicSequenceNumberGenerator",
                top instanceof BasicSequenceNumberGenerator);

        // postHandle should pop the object and register it with the context.
        handler.postHandle(mic, model);
        assertTrue("MIC object stack should be empty after postHandle", mic.isObjectStackEmpty());
        assertSame("Context must hold the same generator instance",
                top, context.getSequenceNumberGenerator());
    }

    /**
     * When the model does not provide a class name, the handler goes into error mode
     * and does not push anything onto the MIC stack.
     */
    @Test
    public void testHandleMissingClassName() throws Exception {
        Model model = new TestSequenceNumberGeneratorModel(null); // null => missing

        handler.handle(mic, model);

        // No object should have been pushed.
        assertTrue("Object stack must stay empty when className is missing", mic.isObjectStackEmpty());

        // postHandle should be a no‑op because the handler is in error state.
        handler.postHandle(mic, model);
        assertNull("Context must not have a generator after error", context.getSequenceNumberGenerator());
    }

    /**
     * An invalid class name triggers a {@link ModelHandlerException} and puts the
     * handler into error state.
     */
    @Test(expected = ModelHandlerException.class)
    public void testHandleWithInvalidClassNameThrows() throws Exception {
        Model model = new TestSequenceNumberGeneratorModel("non.existent.ClassName");

        try {
            handler.handle(mic, model);
        } finally {
            // Even though an exception is thrown, the handler must be in error mode.
            assertTrue("Handler should be in error state after failed instantiation",
                    (Boolean) getPrivateField(handler, "inError"));
        }
    }

    /**
     * postHandle should warn (via the status manager) when the object on the stack
     * is *not* the one that was pushed during handle().
     */
    @Test
    public void testPostHandleMismatchedObjectWarns() throws Exception {
        // First, push a legitimate generator.
        String fqcn = BasicSequenceNumberGenerator.class.getName();
        Model model = new TestSequenceNumberGeneratorModel(fqcn);
        handler.handle(mic, model);

        // Replace the top of the stack with a different object.
        mic.popObject(); // remove the correct one
        mic.pushObject(new Object()); // push a wrong one

        // Capture the messages recorded by the SimpleStatusManager.
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        handler.postHandle(mic, model);

        // The warning message should be present.
        boolean foundWarn = sm.messages.stream()
                .anyMatch(msg -> msg.contains("The object at the of the stack is not the hook pushed earlier"));
        assertTrue("A warning about mismatched stack object must be logged", foundWarn);

        // Because of the mismatch, the generator must not be registered.
        assertNull("Context must not have registered the generator after mismatch",
                context.getSequenceNumberGenerator());
    }

    // -------------------------------------------------------------------------
    // Utility: reflective access to private fields (used only for test assertions)
    // -------------------------------------------------------------------------
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
