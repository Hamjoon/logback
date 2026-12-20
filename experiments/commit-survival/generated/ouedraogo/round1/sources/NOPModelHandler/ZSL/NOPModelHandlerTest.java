package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.StatusManager;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Test suite for {@link NOPModelHandler}.
 *
 * The tests focus on the concrete behaviour of NOPModelHandler
 * (constructor, {@code makeInstance}, {@code handle}) as well as on the
 * inherited members from {@link ModelHandlerBase}. No external mocking
 * frameworks are used – a simple in‑memory {@link Context} implementation
 * is provided for the purpose of the tests.
 */
public class NOPModelHandlerTest {

    /**
     * Very small {@link Context} implementation that satisfies the interface
     * contract with no‑op / stub behaviour. All methods return {@code null}
     * or empty collections where appropriate.
     */
    private static class SimpleContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return null;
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
            return "SimpleContext";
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
            return this;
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
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper method to build a fresh {@link NOPModelHandler} with a
     * {@link SimpleContext}.
     */
    private NOPModelHandler createHandler() {
        Context ctx = new SimpleContext();
        return new NOPModelHandler(ctx);
    }

    @Test
    public void testConstructorSetsContext() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertSame("Context passed to constructor must be stored", ctx, handler.getContext());
    }

    @Test
    public void testMakeInstanceCreatesHandlerWithSameContext() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must return a non‑null instance", handler);
        assertSame("Factory‑created handler must retain the supplied context", ctx, handler.getContext());
    }

    @Test
    public void testHandleDoesNothingButDoesNotThrow() throws Exception {
        NOPModelHandler handler = createHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        Model model = new Model();

        // Pre‑conditions: model is untouched
        assertFalse("Model should not be marked as handled initially", model.isHandled());
        assertFalse("Model should not be marked as skipped initially", model.isSkipped());

        // The method under test – should not throw any exception
        handler.handle(mic, model);

        // Post‑conditions: still untouched
        assertFalse("Model must remain unhandled after NOP handle", model.isHandled());
        assertFalse("Model must remain unskipped after NOP handle", model.isSkipped());
    }

    @Test
    public void testPostHandleDoesNotThrow() throws Exception {
        NOPModelHandler handler = createHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        Model model = new Model();

        // postHandle is defined in the base class; default implementation is a no‑op.
        // The test simply ensures that invoking it does not raise an exception.
        handler.postHandle(mic, model);
    }

    @Test
    public void testToStringIsNeverNull() {
        NOPModelHandler handler = createHandler();
        String repr = handler.toString();
        assertNotNull("toString() must never return null", repr);
        // The exact format is unspecified; we only assert that it contains the class name.
        assertTrue("toString() should contain the class name", repr.contains(NOPModelHandler.class.getSimpleName()));
    }

    @Test
    public void testProtectedMethodsAreCallableWithinPackage() {
        NOPModelHandler handler = createHandler();
        Model model = new Model();

        // getSupportedModelClass() is protected; we are in the same package, so it is accessible.
        Class<? extends Model> supported = handler.getSupportedModelClass();
        // The concrete implementation in ModelHandlerBase may return null; we only verify that the call succeeds.
        // No assertion on the actual value – just that it does not throw.

        // isSupportedModelType(Model) is also protected.
        boolean isSupported = handler.isSupportedModelType(model);
        // Again, we only verify that the method executes without throwing.
        // The boolean value depends on the base class implementation, so we do not assert its truth.
    }
}
