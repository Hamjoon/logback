package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link StatusListenerModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class StatusListenerModelHandler_makeInstance_1_STest {

    /**
     * A simple {@link StatusListener} implementation that also implements {@link ContextAware}
     * and {@link LifeCycle}. It records whether {@code start()} has been invoked.
     */
    public static class DummyStatusListener implements StatusListener, ContextAware, LifeCycle {

        private Context context;
        private boolean started = false;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        // New method introduced in newer Logback versions
        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test
        }

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }
    }

    @Test
    public void testMakeInstance() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context (no behaviour needed, just a placeholder)
        Context mockContext = org.mockito.Mockito.mock(Context.class);

        // create a StatusListenerModel that points to our DummyStatusListener class
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName(DummyStatusListener.class.getName());

        // create a minimal ModelInterpretationContext that returns the model above.
        // We subclass the concrete class and override the method that the handler
        // uses to obtain the model. This avoids reliance on a method that may not
        // be present in the version under test.
        ModelInterpretationContext mic = new ModelInterpretationContext() {
            @Override
            public Model getModel() {
                return model;
            }
        };

        // ----- act -----------------------------------------------------------
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mic);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be a StatusListenerModelHandler",
                handler instanceof StatusListenerModelHandler);

        // The created listener is stored in a private field called "object".
        // Use reflection to retrieve it (the public API does not expose it).
        java.lang.reflect.Field objectField = StatusListenerModelHandler.class.getDeclaredField("object");
        objectField.setAccessible(true);
        Object createdObj = objectField.get(handler);

        assertNotNull("Created object should not be null", createdObj);
        assertTrue("Created object should be a StatusListener",
                createdObj instanceof StatusListener);
        assertTrue("Created object should be our DummyStatusListener",
                createdObj instanceof DummyStatusListener);

        DummyStatusListener dummy = (DummyStatusListener) createdObj;

        // Verify that the context was injected
        assertSame("Context should be set on the listener", mockContext, dummy.getContext());

        // Verify that the listener was started (LifeCycle.start() should have been called)
        assertTrue("Listener should be started", dummy.isStarted());

        // Verify that the class name matches the expected one
        assertThat(dummy.getClass().getName(), Matchers.equalTo(DummyStatusListener.class.getName()));
    }
}
