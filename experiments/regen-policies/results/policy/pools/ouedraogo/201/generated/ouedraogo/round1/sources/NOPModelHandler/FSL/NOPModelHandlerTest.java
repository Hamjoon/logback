package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledFuture;
import java.util.List;
import java.util.Stack;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Tests for {@link NOPModelHandler}. The class does not contain any
 * business logic – it merely stores the {@link Context} and provides a
 * no‑op {@code handle()} implementation.  The tests therefore focus on
 * construction, inheritance contracts and the fact that the no‑op
 * methods really do nothing (i.e. they do not throw, nor modify the
 * supplied {@link Model}).
 *
 * A minimal {@link Context} implementation is provided as an inner
 * class because the library does not expose a concrete implementation
 * in the public API that can be instantiated directly.
 */
public class NOPModelHandlerTest {

    /** Simple stub that satisfies the {@link Context} contract for the
     *  purpose of these tests.  All methods return harmless defaults or
     *  {@code null}. */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Helper that creates a fresh {@link ModelInterpretationContext}
     *  backed by {@link SimpleContext}. */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /** Helper that creates a fresh {@link Model} instance. The
     *  {@code Model} class in Logback is concrete, so we can instantiate it
     *  directly. */
    private Model newModel() {
        return new Model();
    }

    @Test
    public void constructorShouldStoreContext() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertSame("Handler must keep the context supplied to the constructor", ctx, handler.getContext());
    }

    @Test
    public void makeInstanceShouldReturnNewHandlerWithSameContext() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = newMic(); // can be null as method does not use it
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertSame("Factory‑created handler must keep the same context", ctx, handler.getContext());
    }

    @Test
    public void handleDoesNothingAndLeavesModelUnchanged() {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        Model model = newModel();

        // Record initial state
        boolean initiallyHandled = model.isHandled();
        boolean initiallySkipped = model.isSkipped();
        String initialTag = model.getTag();

        handler.handle(newMic(), model);

        // The model must stay exactly as it was before the call
        assertEquals("handle() must not mark the model as handled", initiallyHandled, model.isHandled());
        assertEquals("handle() must not mark the model as skipped", initiallySkipped, model.isSkipped());
        assertEquals("handle() must not modify the tag", initialTag, model.getTag());
    }

    @Test
    public void handleAcceptsNullModelGracefully() {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        // The implementation does not touch the model, therefore a null argument
        // must not cause a NullPointerException.
        handler.handle(newMic(), null);
        // No assertion – test passes if no exception is thrown.
    }

    @Test
    public void postHandleIsInheritedNoOp() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        Model model = newModel();
        // postHandle is defined in ModelHandlerBase and is a no‑op for the base class.
        handler.postHandle(newMic(), model);
        // No exception means the method behaved as expected.
    }

    @Test
    public void toStringShouldContainClassName() {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        String s = handler.toString();
        assertNotNull("toString() must not return null", s);
        assertTrue("toString() should contain the simple class name",
                s.contains(NOPModelHandler.class.getSimpleName()));
    }

    /**
     * The two protected methods defined in {@link ModelHandlerBase} are not
     * part of the public API, but they can be exercised via reflection to
     * increase coverage.
     */
    @Test
    public void protectedMethodsViaReflection() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        Model model = newModel();

        // getSupportedModelClass()
        java.lang.reflect.Method getSupportedModelClass = ModelHandlerBase.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClass.setAccessible(true);
        Class<?> supported = (Class<?>) getSupportedModelClass.invoke(handler);
        // The base implementation returns null; the concrete handler does not override it.
        assertNull("Base implementation returns null for supported model class", supported);

        // isSupportedModelType(Model)
        java.lang.reflect.Method isSupported = ModelHandlerBase.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        isSupported.setAccessible(true);
        boolean result = (boolean) isSupported.invoke(handler, model);
        // With a null supported class the method should return false.
        assertFalse("Base implementation should return false when no supported class is defined", result);
    }
}
