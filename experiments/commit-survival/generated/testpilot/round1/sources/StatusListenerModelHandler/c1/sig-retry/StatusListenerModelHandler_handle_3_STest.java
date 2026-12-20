package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link StatusListenerModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class StatusListenerModelHandler_handle_3_STest {

    /**
     * Simple {@link StatusListener} implementation that records the context it receives
     * and whether {@link #start()} has been invoked. It also implements {@link ContextAware}
     * so that the handler can set the context on it.
     */
    public static class RecordingStatusListener implements StatusListener, ContextAware {

        static Context receivedContext;
        static boolean started = false;

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
            receivedContext = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // ----- ContextAware methods (no‑op for the test) -----
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}

        // ----- LifeCycle methods -----
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {}

        @Override
        public boolean isStarted() {
            return started;
        }

        // ----- StatusListener method (no‑op) -----
        @Override
        public void addStatusEvent(Status status) {}
    }

    @Test
    public void testHandle() throws Exception {
        // Reset static recording fields
        RecordingStatusListener.receivedContext = null;
        RecordingStatusListener.started = false;

        // Mock the Logback Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockIC.getContext()).thenReturn(mockContext);

        // Build a StatusListenerModel that refers to our RecordingStatusListener class
        StatusListenerModel model = new StatusListenerModel();
        // The fully‑qualified name of the inner test class
        model.setClazz(RecordingStatusListener.class.getName());

        // Create the handler under test (it needs the Context)
        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);

        // Invoke the method under test
        handler.handle(mockIC, model);

        // Verify that the listener received the correct Context
        assertThat("Context should be injected into the listener",
                RecordingStatusListener.receivedContext, sameInstance(mockContext));

        // Verify that the listener was started
        assertTrue("Listener should have been started", RecordingStatusListener.started);

        // Verify that the listener was added to the StatusManager
        Mockito.verify(mockStatusManager).add(Mockito.argThat(
                (StatusListener listener) -> listener instanceof RecordingStatusListener));
    }
}
