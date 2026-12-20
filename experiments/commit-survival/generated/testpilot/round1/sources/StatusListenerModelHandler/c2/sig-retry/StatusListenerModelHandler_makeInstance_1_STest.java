package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Test for {@link StatusListenerModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class StatusListenerModelHandler_makeInstance_1_STest {

    /**
     * A minimal {@link StatusListener} implementation that also implements {@link ContextAware}
     * and {@link LifeCycle} so we can verify that the created instance is correctly wired.
     */
    public static class MyStatusListener implements StatusListener, ContextAware, LifeCycle {

        private Context context;
        private boolean started = false;

        // ----- ContextAware -------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for the test
        }

        // ----- LifeCycle ----------------------------------------------------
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

        // ----- StatusListener ------------------------------------------------
        @Override
        public void addStatusEvent(Status status) {
        }
    }

    @Test
    public void testMakeInstance() {
        // Mock the Logback Context
        Context mockContext = Mockito.mock(Context.class);

        // Prepare a StatusListenerModel that points to our dummy implementation
        StatusListenerModel model = new StatusListenerModel();
        // In the current Logback API the setter is called setClassName
        model.setClassName(MyStatusListener.class.getName());

        // Create a minimal ModelInterpretationContext that returns the model above.
        // The real class has a public no‑arg constructor, so we can subclass it.
        ModelInterpretationContext mic = new ModelInterpretationContext() {
            @Override
            public Model getModel() {
                return model;
            }
        };

        // Invoke the method under test
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mic);

        // The handler should not be null
        assertNotNull("Handler should not be null", handler);

        // The handler should hold an instance of MyStatusListener
        Object instance = handler.getInstance();
        assertNotNull("Handler instance should not be null", instance);
        assertTrue("Handler instance should be MyStatusListener",
                instance instanceof MyStatusListener);

        MyStatusListener listener = (MyStatusListener) instance;

        // Verify that the context was injected
        assertSame("Context should be set on the listener", mockContext, listener.getContext());

        // Verify that the listener was started (LifeCycle.start() should have been called)
        assertTrue("Listener should be started", listener.isStarted());

        // Additionally, ensure that the handler instance also implements StatusListener
        assertTrue("Handler instance should implement StatusListener",
                listener instanceof StatusListener);
    }
}
