package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerModelHandler_postHandle_4_STest {

    /**
     * Verifies that {@link StatusListenerModelHandler#postHandle(ModelInterpretationContext, Model)}
     * correctly instantiates the {@link StatusListener} defined in the model, sets the
     * {@link Context} on it and registers it with the {@link StatusManager}.
     */
    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Logback Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(mockContext);

        // create a StatusListenerModel that points to our dummy listener class
        StatusListenerModel model = new StatusListenerModel();
        // the attribute in the XML is called "class", the model follows that naming via "clazz"
        model.setClazz(DummyStatusListener.class.getName());

        // ----- act -----------------------------------------------------------
        // StatusListenerModelHandler requires a Context in its constructor
        new StatusListenerModelHandler(mockContext).postHandle(mic, model);

        // ----- assert --------------------------------------------------------
        // capture the listener that was added to the StatusManager
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        StatusListener capturedListener = captor.getValue();
        assertNotNull("A StatusListener should have been added", capturedListener);
        assertTrue("The added listener must be an instance of DummyStatusListener",
                capturedListener instanceof DummyStatusListener);

        // the handler must have called setContext on the listener
        DummyStatusListener dummy = (DummyStatusListener) capturedListener;
        assertSame("The listener's context must be the same Context supplied by MIC",
                mockContext, dummy.getContext());
    }

    /**
     * Minimal {@link StatusListener} implementation used only for the test.
     * It records the {@link Context} it receives via {@code setContext}.
     */
    public static class DummyStatusListener implements StatusListener, LifeCycle {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addStatusEvent(Status status) {
            // no‑op for test
        }

        // LifeCycle methods – no‑op implementations
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }
}
