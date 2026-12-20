package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructors and factory method.</li>
 *   <li>Behaviour of {@code handle(...)} – it must be a no‑op and must not
 *       throw for any combination of {@code null} arguments.</li>
 *   <li>Basic edge‑cases such as passing {@code null} for the {@link Context}
 *       or the other parameters.</li>
 *   <li>Inherited methods that are not overridden (e.g. {@code toString()})
 *       to ensure they behave sensibly.</li>
 * </ul>
 */
public class NOPModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used in the tests.
     * All methods return harmless defaults – this is sufficient because the
     * class under test only stores the reference and never calls any of the
     * {@code Context} methods.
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
            return null;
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

    /* --------------------------------------------------------------------- */
    /*  1.  Constructor tests                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldStoreProvidedContext() {
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertSame("Handler must retain the context supplied to the constructor",
                ctx, handler.getContext());
    }

    @Test
    public void constructor_ShouldAcceptNullContext() {
        NOPModelHandler handler = new NOPModelHandler(null);
        assertNull("Context should be null when constructor receives null",
                handler.getContext());
    }

    /* --------------------------------------------------------------------- */
    /*  2.  Factory method (makeInstance) tests                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void makeInstance_ShouldCreateHandlerWithGivenContext() {
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, null);
        assertNotNull("Factory must return a non‑null handler", handler);
        assertSame("Handler created by factory must hold the supplied context",
                ctx, handler.getContext());
    }

    @Test
    public void makeInstance_ShouldHandleNullContextGracefully() {
        NOPModelHandler handler = NOPModelHandler.makeInstance(null, null);
        assertNotNull("Factory must still return a handler when context is null", handler);
        assertNull("Handler context must be null when factory receives null", handler.getContext());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  handle(...) behaviour tests                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void handle_ShouldDoNothingWhenAllArgumentsAreNonNull() {
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        model.setTag("originalTag");
        model.setLineNumber(123);

        handler.handle(mic, model);

        // Verify that the model has not been altered by the no‑op handler
        assertEquals("Tag must stay unchanged", "originalTag", model.getTag());
        assertEquals("Line number must stay unchanged", 123, model.getLineNumber());
        assertFalse("Model must not be marked as handled", model.isHandled());
        assertFalse("Model must not be marked as skipped", model.isSkipped());
    }

    @Test
    public void handle_ShouldAcceptNullInterpretationContext() {
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        Model model = new Model();
        // No exception expected – the method is a no‑op
        try {
            handler.handle(null, model);
        } catch (Exception e) {
            fail("handle(null, model) must not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void handle_ShouldAcceptNullModel() {
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // No exception expected – the method is a no‑op
        try {
            handler.handle(mic, null);
        } catch (Exception e) {
            fail("handle(mic, null) must not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void handle_ShouldAcceptBothParametersNull() {
        NOPModelHandler handler = new NOPModelHandler(null);
        // No exception expected
        try {
            handler.handle(null, null);
        } catch (Exception e) {
            fail("handle(null, null) must not throw any exception, but threw: " + e);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Inherited methods sanity checks                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_ShouldNeverReturnNull() {
        NOPModelHandler handler = new NOPModelHandler(null);
        assertNotNull("toString() must never return null", handler.toString());
    }

    @Test
    public void postHandle_ShouldNotThrowWhenCalled() throws Exception {
        // postHandle is inherited from ModelHandlerBase and has an empty default
        // implementation – we only verify that it can be invoked without error.
        SimpleContext ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        handler.postHandle(mic, model); // should complete silently
    }
}
