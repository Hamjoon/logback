package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_postHandle_4_STest {

    /**
     * A simple {@link StatusListener} implementation that also implements {@link ContextAware}
     * and {@link LifeCycle}. It records the {@link Context} it receives and whether {@code start()}
     * has been invoked.
     */
    public static class TestStatusListener implements StatusListener, ContextAware, LifeCycle {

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
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }

        // The method required by newer Logback versions of ContextAware
        @Override
        public void addStatus(Status status) { }

        // ----- LifeCycle ---------------------------------------------------
        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() {
            return this.started;
        }

        // ----- StatusListener ------------------------------------------------
        @Override
        public void addStatusEvent(Status status) { }
    }

    @Test
    public void testPostHandle() {
        // Mock the Logback Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // Build a StatusListenerModel that points to our concrete TestStatusListener class
        StatusListenerModel slModel = new StatusListenerModel();
        slModel.setClassName(TestStatusListener.class.getName());

        // Execute the method under test – the handler now requires a Context in its ctor
        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        handler.postHandle(mic, slModel);

        // Capture the listener that was added to the StatusManager
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        Mockito.verify(mockStatusManager).add(captor.capture());

        StatusListener addedListener = captor.getValue();
        assertNotNull("A listener should have been added to the StatusManager", addedListener);
        assertTrue("The added listener should be an instance of TestStatusListener",
                addedListener instanceof TestStatusListener);

        TestStatusListener testListener = (TestStatusListener) addedListener;

        // Verify that the listener received the correct Context
        assertSame("The listener should have been given the same Context as the MIC",
                mockContext, testListener.getContext());

        // Verify that the listener was started
        assertTrue("The listener's start() method should have been invoked", testListener.isStarted());
    }
}
