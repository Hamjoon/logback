package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_handle_3_SBTest {

    /**
     * Tests the successful handling of a {@link StatusListenerModel}.
     * The test verifies that:
     * <ul>
     *   <li>The class name is resolved via {@code ModelInterpretationContext#getImport}.</li>
     *   <li>An instance of the requested {@link StatusListener} is created.</li>
     *   <li>The instance is added to the {@link StatusManager}.</li>
     *   <li>If the instance implements {@link ContextAware}, the context is set.</li>
     *   <li>The instance is pushed onto the {@link ModelInterpretationContext} stack.</li>
     * </ul>
     */
    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the surrounding infrastructure
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        Mockito.when(ic.getContext()).thenReturn(context);

        // Mock the model that carries the class name
        StatusListenerModel slModel = Mockito.mock(StatusListenerModel.class);
        String className = DummyStatusListener.class.getName();
        Mockito.when(slModel.getClassName()).thenReturn(className);
        // No import translation in this test
        Mockito.when(ic.getImport(className)).thenReturn(className);

        // The status manager should accept the listener
        Mockito.when(statusManager.add(Mockito.any(StatusListener.class))).thenReturn(true);

        // The handler under test
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        // ----- Act -----------------------------------------------------------
        handler.handle(ic, slModel);

        // ----- Assert --------------------------------------------------------
        // Capture the object that was pushed onto the interpretation context
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(ic).pushObject(pushCaptor.capture());
        Object pushed = pushCaptor.getValue();

        // It must be an instance of our dummy listener
        assertTrue("Pushed object should be a DummyStatusListener", pushed instanceof DummyStatusListener);
        DummyStatusListener listener = (DummyStatusListener) pushed;

        // The listener must have received the context (ContextAware contract)
        assertSame("Context should be set on the listener", context, listener.getContext());

        // The same instance must have been added to the status manager
        Mockito.verify(statusManager).add(listener);
    }

    /**
     * Minimal {@link StatusListener} implementation that also implements {@link ContextAware}
     * so that we can verify the context injection performed by the handler.
     */
    public static class DummyStatusListener implements StatusListener, ContextAware {

        private Context context;

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
            // No‑op for the test
        }

        // ----- ContextAware contract -------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addError(String msg) {
            // No‑op for the test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // No‑op for the test
        }

        @Override
        public void addInfo(String msg) {
            // No‑op for the test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // No‑op for the test
        }

        @Override
        public void addWarn(String msg) {
            // No‑op for the test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // No‑op for the test
        }

        // ----- StatusListener lifecycle ------------------------------------------------
        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }
}
