package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StatusListenerModelHandler_handle_3_SBTest {

    /**
     * Verifies that {@link StatusListenerModelHandler#handle(ModelInterpretationContext, Model)}
     * correctly instantiates a {@link StatusListener}, registers it with the {@link StatusManager},
     * sets the {@link Context} when the listener implements {@link ContextAware}, and pushes the
     * listener onto the {@link ModelInterpretationContext} stack.
     */
    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // dummy class name
        String className = DummyStatusListener.class.getName();

        // mock the model that supplies the class name
        StatusListenerModel model = mock(StatusListenerModel.class);
        when(model.getClassName()).thenReturn(className);

        // mock the interpretation context and its collaborators
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        Context context = mock(Context.class);
        StatusManager statusManager = mock(StatusManager.class);

        when(ic.getImport(className)).thenReturn(className);          // no import translation
        when(ic.getContext()).thenReturn(context);
        when(context.getStatusManager()).thenReturn(statusManager);
        when(statusManager.add(ArgumentMatchers.any(StatusListener.class))).thenReturn(true);

        // instance under test (requires a Context in the constructor)
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        // ----- act -----------------------------------------------------------
        handler.handle(ic, model);

        // ----- assert --------------------------------------------------------
        // capture the object that was pushed onto the context stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        verify(ic).pushObject(pushCaptor.capture());
        Object pushed = pushCaptor.getValue();

        // it must be an instance of our dummy listener
        assertThat(pushed, instanceOf(DummyStatusListener.class));

        // the same instance must have been added to the status manager
        ArgumentCaptor<StatusListener> addCaptor = ArgumentCaptor.forClass(StatusListener.class);
        verify(statusManager).add(addCaptor.capture());
        assertSame(pushed, addCaptor.getValue());

        // because DummyStatusListener implements ContextAware, its context must be set
        DummyStatusListener listener = (DummyStatusListener) pushed;
        assertSame(context, listener.getContext());
    }

    // -----------------------------------------------------------------------
    // A minimal StatusListener implementation used only for the test.
    // It also implements ContextAware so we can verify that the handler sets the
    // context correctly.
    // -----------------------------------------------------------------------
    public static class DummyStatusListener implements StatusListener, ContextAware {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // ContextAware requires this method – we provide a no‑op implementation.
        @Override
        public void addStatus(Status status) {
            // no‑op for test
        }

        // No‑op implementations of the StatusListener contract
        @Override public void addStatusEvent(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }
}
