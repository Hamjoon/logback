package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
        }
    }

    @Test
    public void testMakeInstance() {
        // Mock the Logback Context
        Context mockContext = Mockito.mock(Context.class);

        // Prepare a StatusListenerModel that points to our dummy implementation
        StatusListenerModel model = new StatusListenerModel();
        model.setClass(MyStatusListener.class.getName());

        // Mock the ModelInterpretationContext to return the above model
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getModel()).thenReturn((Model) model);

        // Invoke the method under test
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mic);

        // The handler should be an instance of MyStatusListener
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be instance of MyStatusListener",
                handler instanceof MyStatusListener);

        MyStatusListener listener = (MyStatusListener) handler;

        // Verify that the context was injected
        assertSame("Context should be set on the listener", mockContext, listener.getContext());

        // Verify that the listener was started (LifeCycle.start() should have been called)
        assertTrue("Listener should be started", listener.isStarted());

        // Additionally, ensure that the handler is also a StatusListener (as required by the API)
        assertTrue("Handler should implement StatusListener", listener instanceof StatusListener);
    }
}
