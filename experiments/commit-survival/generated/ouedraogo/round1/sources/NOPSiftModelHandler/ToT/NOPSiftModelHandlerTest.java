package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link NOPSiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and context handling</li>
 *   <li>Factory method {@code makeInstance}</li>
 *   <li>Supported model class reporting</li>
 *   <li>Inherited {@code isSupportedModelType}</li>
 *   <li>Behaviour of {@code handle} (no‑op, no exception, no side‑effects)</li>
 *   <li>Behaviour of {@code postHandle} (no‑op, no exception)</li>
 *   <li>Edge cases such as {@code null} arguments</li>
 * </ul>
 *
 * A minimal in‑package implementation of {@link Context} (named {@code SimpleContext})
 * is provided so that we do not rely on external concrete classes or on mocking
 * library interfaces, in accordance with the exercise constraints.
 */
public class NOPSiftModelHandlerTest {

    /**
     * Very small concrete {@link Context} implementation sufficient for the
     * tests. All methods return simple defaults; only the object/property
     * maps are functional because they are the only ones accessed indirectly
     * by the classes under test.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name;
        private final AtomicLong birthTime = new AtomicLong(System.currentTimeMillis());

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return birthTime.get(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /*** 1. Constructor – context must be stored and retrievable ***/
    @Test
    public void constructor_shouldStoreContext() {
        SimpleContext ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertSame("Handler must retain the context supplied to the constructor", ctx, handler.getContext());
    }

    /*** 2. makeInstance – static factory creates a handler with the given context ***/
    @Test
    public void makeInstance_shouldCreateHandlerWithProvidedContext() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory must not return null", handler);
        assertSame("Factory‑created handler must hold the supplied context", ctx, handler.getContext());
    }

    /*** 3. getSupportedModelClass – must return SiftModel.class ***/
    @Test
    public void getSupportedModelClass_shouldReturnSiftModelClass() {
        SimpleContext ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertEquals("Supported model class must be SiftModel", SiftModel.class, handler.getSupportedModelClass());
    }

    /*** 4. isSupportedModelType – true for SiftModel, false for generic Model ***/
    @Test
    public void isSupportedModelType_behaviour() {
        SimpleContext ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        Model sift = new SiftModel();
        Model generic = new Model();

        assertTrue("SiftModel must be recognised as supported", handler.isSupportedModelType(sift));
        assertFalse("Plain Model must NOT be recognised as supported", handler.isSupportedModelType(generic));
    }

    /*** 5. handle – should be a no‑op, not throw, and leave the model unchanged ***/
    @Test
    public void handle_shouldDoNothingAndNotThrow() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        SiftModel model = new SiftModel();
        model.setTag("originalTag");
        model.setLineNumber(42);
        model.addText("some text");

        // invoke handle – it must not throw
        handler.handle(mic, model);

        // verify that the model is exactly as it was before the call
        assertEquals("Tag must remain unchanged", "originalTag", model.getTag());
        assertEquals("Line number must remain unchanged", 42, model.getLineNumber());
        assertEquals("Body text must remain unchanged", "some text", model.getBodyText());
    }

    /*** 6. handle – accepting a null model must also not throw (no‑op) ***/
    @Test
    public void handle_withNullModel_shouldNotThrow() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);

        // null model – the method body is empty, so no exception is expected
        handler.handle(mic, null);
    }

    /*** 7. postHandle – inherited implementation must be a no‑op and not throw ***/
    @Test
    public void postHandle_shouldDoNothingAndNotThrow() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        SiftModel model = new SiftModel();

        try {
            handler.postHandle(mic, model);
        } catch (ModelHandlerException e) {
            fail("postHandle must not throw ModelHandlerException: " + e);
        }
    }

    /*** 8. toString – inherited from Object; ensure it does not return null ***/
    @Test
    public void toString_shouldReturnNonNullString() {
        SimpleContext ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertNotNull("toString must never return null", handler.toString());
    }
}
