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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerModelHandler_handle_3_STest {

    /**
     * Verify that {@link StatusListenerModelHandler#handle(ModelInterpretationContext, Model)}
     * correctly instantiates a {@link StatusListener}, registers it with the {@link StatusManager},
     * injects the {@link Context}, and starts it if it implements {@link LifeCycle}.
     */
    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the interpretation context and its associated Context/StatusManager
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);

        Mockito.when(ic.getContext()).thenReturn(context);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // create a model that points to our dummy listener class
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName(DummyListener.class.getName());

        // handler under test – the constructor requires a Context
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        // ----- act -----------------------------------------------------------
        handler.handle(ic, model);

        // ----- assert --------------------------------------------------------
        // capture the listener that was added to the status manager
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        Mockito.verify(statusManager).add(captor.capture());

        StatusListener addedListener = captor.getValue();
        assertThat("Added listener should be an instance of DummyListener",
                addedListener, instanceOf(DummyListener.class));

        DummyListener dummy = (DummyListener) addedListener;

        // verify that the context was injected
        assertSame("Context should be injected into the listener", context, dummy.injectedContext);
        // verify that the listener was started (LifeCycle.start() called)
        assertTrue("Listener should have been started", dummy.started);
    }

    // -----------------------------------------------------------------------
    // A minimal StatusListener implementation used only for this test.
    // It records the injected Context and whether start() was invoked.
    // -----------------------------------------------------------------------
    public static class DummyListener implements StatusListener, ContextAware, LifeCycle {

        Context injectedContext = null;
        boolean started = false;

        // ----- ContextAware -------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.injectedContext = context;
        }

        @Override
        public Context getContext() {
            return injectedContext;
        }

        @Override
        public void addError(String msg) {
            // no‑op for the test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for the test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for the test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for the test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for the test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for the test
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for the test
        }

        // ----- StatusListener ------------------------------------------------
        @Override
        public void addStatusEvent(Status status) {
            // no‑op for the test
        }

        // ----- LifeCycle ----------------------------------------------------
        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }
}
