package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.List;
import java.util.Stack;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPModelHandlerTest {

    /**
     * Minimal {@link Context} implementation sufficient for the tests.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Very small {@link StatusManager} implementation – only needed to satisfy the Context contract.
     */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(ch.qos.logback.core.status.Status status) { /* no‑op */ }
        @Override public void add(ch.qos.logback.core.status.Status status, int i) { /* no‑op */ }
        @Override public void add(ch.qos.logback.core.status.Status status, int i, ch.qos.logback.core.spi.ContextAware origin) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public List<ch.qos.logback.core.status.Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public int getLevel() { return 0; }
    }

    /**
     * Helper to create a fresh {@link ModelInterpretationContext} backed by a {@link SimpleContext}.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    @Test
    public void testConstructorAssignsContext() {
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertSame("Handler should retain the context supplied to the constructor", ctx, handler.getContext());
    }

    @Test
    public void testMakeInstanceFactoryCreatesHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = newMic();
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method should not return null", handler);
        assertSame("Factory‑created handler must keep the supplied context", ctx, handler.getContext());
        assertTrue("Factory‑created instance must be of type NOPModelHandler", handler instanceof NOPModelHandler);
    }

    @Test
    public void testHandleDoesNotModifyModel() {
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);

        Model model = new Model();
        model.setTag("originalTag");
        model.setLineNumber(42);
        model.addText("original body");

        // Capture state before handling
        String beforeTag = model.getTag();
        int beforeLine = model.getLineNumber();
        String beforeBody = model.getBodyText();

        // Invoke the no‑op handler
        handler.handle(newMic(), model);

        // Verify that nothing changed
        assertEquals("Tag must remain unchanged after handle()", beforeTag, model.getTag());
        assertEquals("Line number must remain unchanged after handle()", beforeLine, model.getLineNumber());
        assertEquals("Body text must remain unchanged after handle()", beforeBody, model.getBodyText());
    }

    @Test
    public void testPostHandleDoesNotThrow() {
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        Model model = new Model();

        // postHandle is declared in ModelHandlerBase; the default implementation is a no‑op.
        // The test simply ensures that invoking it does not result in an exception.
        try {
            handler.postHandle(newMic(), model);
        } catch (Exception e) {
            fail("postHandle should not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void testToStringContainsClassName() {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        String s = handler.toString();
        assertNotNull("toString() must not return null", s);
        assertThat("toString() should contain the simple class name", s, containsString(NOPModelHandler.class.getSimpleName()));
    }

    @Test
    public void testSupportedModelClassAndIsSupportedModelTypeDefaults() {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());

        // By default ModelHandlerBase returns null for supported class; we verify that contract.
        Class<? extends Model> supported = handler.getSupportedModelClass();
        assertNull("Default getSupportedModelClass() is expected to be null for NOPModelHandler", supported);

        // Since supported class is null, isSupportedModelType should safely return false for any model.
        Model anyModel = new Model();
        assertFalse("isSupportedModelType should return false when no supported class is defined", handler.isSupportedModelType(anyModel));
    }
}
