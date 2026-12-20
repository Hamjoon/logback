package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_handle_3_STest {

    /**
     * A dummy {@link StatusListener} that also implements {@link LifeCycle} and {@link ContextAware}
     * so we can verify that the handler correctly wires the object.
     */
    public static class DummyStatusListener implements StatusListener, LifeCycle, ContextAware {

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
        public void addStatus(Status status) {
            // no‑op for test
        }

        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test (new method in recent Logback versions)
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

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockIC.getContext()).thenReturn(mockContext);

        // Prepare a StatusListenerModel with the fully‑qualified name of the dummy class
        StatusListenerModel model = new StatusListenerModel();
        // Logback's StatusListenerModel provides a setClass(String) setter.
        model.setClass(DummyStatusListener.class.getName());

        // Create the handler under test (constructor requires a Context)
        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);

        // ----- Act -----------------------------------------------------------
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        handler.handle(mockIC, model);

        // ----- Assert --------------------------------------------------------
        // Verify that the object was pushed onto the interpretation context stack
        Mockito.verify(mockIC).pushObject(captor.capture());
        assertEquals(1, captor.getAllValues().size());

        Object pushed = captor.getValue();
        assertTrue("Pushed object should be a DummyStatusListener", pushed instanceof DummyStatusListener);
        DummyStatusListener listener = (DummyStatusListener) pushed;

        // Verify that the context was set on the listener
        assertSame("Context should be injected into the listener", mockContext, listener.getContext());

        // Verify that the listener was started (LifeCycle.start() should have been called)
        assertTrue("Listener should be started after handling", listener.isStarted());
    }
}
