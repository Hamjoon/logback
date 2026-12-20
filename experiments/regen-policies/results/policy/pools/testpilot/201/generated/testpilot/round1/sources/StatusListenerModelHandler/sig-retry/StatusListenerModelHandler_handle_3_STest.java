package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_handle_3_STest {

    /**
     * Verify that {@link StatusListenerModelHandler#handle(ModelInterpretationContext, Model)}
     * correctly instantiates the class defined in the {@link StatusListenerModel},
     * registers it with the {@link Context}, and starts it when it implements {@link LifeCycle}.
     */
    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a mock Context that will capture the added StatusListener
        Context mockContext = Mockito.mock(Context.class);

        // a mock ModelInterpretationContext that returns the mock Context
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockIC.getContext()).thenReturn(mockContext);

        // a StatusListenerModel that points to the dummy listener class
        StatusListenerModel model = new StatusListenerModel();
        // the attribute name in the XML model is "class", the corresponding setter is setClass(...)
        model.setClass(DummyStatusListener.class.getName());

        // the handler under test – it requires a Context in its constructor
        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);

        // ----- act -----------------------------------------------------------
        handler.handle(mockIC, model);

        // ----- assert ---------------------------------------------------------
        // capture the listener that was added to the context
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        Mockito.verify(mockContext).addStatusListener(captor.capture());

        StatusListener captured = captor.getValue();
        assertNotNull("A StatusListener should have been added to the context", captured);
        assertTrue("The added listener must be an instance of DummyStatusListener",
                captured instanceof DummyStatusListener);

        DummyStatusListener dummy = (DummyStatusListener) captured;
        // the dummy listener should have received the context
        assertSame("The listener must have been given the same Context", mockContext, dummy.getContext());
        // and, because it implements LifeCycle, it must have been started
        assertTrue("The listener's start() method should have been invoked", dummy.isStarted());
    }

    /**
     * Minimal {@link StatusListener} implementation that also implements {@link LifeCycle}
     * and {@link ch.qos.logback.core.spi.ContextAware}. It records whether it has been
     * started and which {@link Context} it received.
     */
    public static class DummyStatusListener implements StatusListener, LifeCycle,
            ch.qos.logback.core.spi.ContextAware {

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
        public void addInfo(String msg) { /* no‑op */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addWarn(String msg) { /* no‑op */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addError(String msg) { /* no‑op */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no‑op */ }

        // ----- StatusListener ------------------------------------------------
        @Override
        public void addStatusEvent(Status status) {
            // no‑op – this dummy listener does not need to process status events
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
    }
}
