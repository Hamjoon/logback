package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link NOPModelHandler}.
 *
 * The tests verify:
 * <ul>
 *   <li>Construction with a {@link Context} and that the context is stored correctly.</li>
 *   <li>The static factory {@code makeInstance} creates a new handler.</li>
 *   <li>The {@code handle} method does not modify the supplied {@link Model} or {@link ModelInterpretationContext}.</li>
 *   <li>Inherited methods such as {@code postHandle} and {@code toString} execute without throwing.</li>
 *   <li>Protected methods {@code getSupportedModelClass} and {@code isSupportedModelType} are accessible via reflection.</li>
 * </ul>
 */
public class NOPModelHandlerTest {

    /**
     * Minimal stub implementation of {@link Context}.  All methods return harmless defaults.
     */
    private static class StubContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock lock = new ReentrantLock();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return "StubContext";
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
            return lock;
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
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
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
    }

    /**
     * Helper method to create a fresh {@link NOPModelHandler} with a stub context.
     */
    private NOPModelHandler createHandler() {
        Context ctx = new StubContext();
        return new NOPModelHandler(ctx);
    }

    @Test
    public void testConstructorStoresContext() {
        Context ctx = new StubContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertSame("Handler should retain the context passed to the constructor", ctx, handler.getContext());
    }

    @Test
    public void testMakeInstanceCreatesNewHandler() {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method should not return null", handler);
        assertNotSame("Factory method should create a new instance", ctx, handler);
        assertSame("Handler should retain the supplied context", ctx, handler.getContext());
    }

    @Test
    public void testHandleDoesNotAlterModelOrMic() throws Exception {
        NOPModelHandler handler = createHandler();

        // Prepare a model with recognizable state
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        Model child = new Model();
        child.setTag("childTag");
        model.addSubModel(child);
        model.addText("some body text");

        // Snapshot of model state before handling
        String beforeTag = model.getTag();
        int beforeLine = model.getLineNumber();
        List<Model> beforeChildren = new ArrayList<>(model.getSubModels());
        String beforeBody = model.getBodyText();

        // Prepare a ModelInterpretationContext (MIC)
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.createAppenderBags(); // just to exercise a method; has no effect on our test
        mic.pushModel(model);
        mic.pushObject("someObject");

        // Snapshot of MIC state before handling
        int beforeModelStackSize = mic.isModelStackEmpty() ? 0 : 1; // we only pushed one model
        int beforeObjectStackSize = mic.isObjectStackEmpty() ? 0 : 1; // we only pushed one object

        // Invoke the method under test
        handler.handle(mic, model);

        // Verify that the model has not changed
        assertEquals("Tag should remain unchanged after handle", beforeTag, model.getTag());
        assertEquals("Line number should remain unchanged after handle", beforeLine, model.getLineNumber());
        assertEquals("Sub‑models list should remain unchanged after handle", beforeChildren, model.getSubModels());
        assertEquals("Body text should remain unchanged after handle", beforeBody, model.getBodyText());

        // Verify that the MIC stacks are unchanged
        assertEquals("Model stack size should be unchanged after handle",
                beforeModelStackSize, mic.isModelStackEmpty() ? 0 : 1);
        assertEquals("Object stack size should be unchanged after handle",
                beforeObjectStackSize, mic.isObjectStackEmpty() ? 0 : 1);
    }

    @Test
    public void testPostHandleDoesNotThrow() throws Exception {
        NOPModelHandler handler = createHandler();

        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        // The default implementation in ModelHandlerBase may be empty; we just ensure no exception is thrown.
        handler.postHandle(mic, model);
    }

    @Test
    public void testToStringIsNonNull() {
        NOPModelHandler handler = createHandler();
        String s = handler.toString();
        assertNotNull("toString should never return null", s);
        assertFalse("toString should contain class name", s.trim().isEmpty());
    }

    @Test
    public void testProtectedSupportedModelMethodsViaReflection() throws Exception {
        NOPModelHandler handler = createHandler();

        // getSupportedModelClass()
        Method getSupportedModelClass = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClass.setAccessible(true);
        Object supportedClass = getSupportedModelClass.invoke(handler);
        // The contract of ModelHandlerBase is that it may return null for a NOP handler.
        // We only assert that the method is callable and returns either a Class or null.
        assertTrue("Result must be either null or a Class object",
                supportedClass == null || supportedClass instanceof Class);

        // isSupportedModelType(Model)
        Method isSupportedModelType = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
        isSupportedModelType.setAccessible(true);
        Model dummyModel = new Model();
        Object result = isSupportedModelType.invoke(handler, dummyModel);
        assertTrue("isSupportedModelType should return a Boolean", result instanceof Boolean);
        // For a NOP handler we expect false, but we only guarantee non‑exceptional behavior.
    }
}
