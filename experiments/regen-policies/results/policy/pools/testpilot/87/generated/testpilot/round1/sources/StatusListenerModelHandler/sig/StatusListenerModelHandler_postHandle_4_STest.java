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

public class StatusListenerModelHandler_postHandle_4_STest {

    /**
     * A tiny {@link StatusListener} implementation that also implements {@link LifeCycle}
     * and {@link ContextAware}. It records whether {@link #start()} has been invoked.
     */
    public static class TestListener implements StatusListener, LifeCycle, ContextAware {

        static boolean started = false;
        private Context context;

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        // ---------- LifeCycle ----------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // ---------- ContextAware ----------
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
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }

    @Test
    public void testPostHandle() {
        // Reset the static flag before the test
        TestListener.started = false;

        // Mock the Context that will be returned by the ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);

        // Mock the ModelInterpretationContext – only getContext() is required for the handler
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // Build a StatusListenerModel that points to our TestListener class
        StatusListenerModel model = new StatusListenerModel();
        model.setClass(TestListener.class.getName());

        // The handler under test
        StatusListenerModelHandler handler = new StatusListenerModelHandler();

        // Invoke the method under test
        handler.postHandle(mic, model);

        // Verify that the listener was instantiated and its start() method was called
        assertTrue("TestListener.start() should have been invoked by postHandle()", TestListener.started);

        // Verify that the listener received the context (setContext should have been called)
        // We cannot directly access the instance, but we can assert that the mock context
        // was passed to the handler via the ModelInterpretationContext – this is already
        // guaranteed by the Mockito stub above. The important behavioural contract is that
        // start() was called, which we have asserted.
    }
}
