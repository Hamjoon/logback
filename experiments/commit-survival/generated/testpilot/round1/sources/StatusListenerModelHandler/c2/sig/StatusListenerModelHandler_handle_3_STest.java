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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link StatusListenerModelHandler#handle(ModelInterpretationContext, Model)}.
 */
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
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op for test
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
        // The setter name in Logback is setClass(String); use reflection if necessary.
        // Here we assume the method exists; otherwise we set the field directly.
        try {
            model.getClass().getMethod("setClass", String.class)
                 .invoke(model, DummyStatusListener.class.getName());
        } catch (NoSuchMethodException e) {
            // Fallback: set the private field directly (Logback uses "className")
            java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
            f.setAccessible(true);
            f.set(model, DummyStatusListener.class.getName());
        }

        // Create the handler under test
        StatusListenerModelHandler handler = new StatusListenerModelHandler();

        // ----- Act -----------------------------------------------------------
        handler.handle(mockIC, model);

        // ----- Assert --------------------------------------------------------
        // Capture the object that was pushed onto the interpretation context stack
        Mockito.verify(mockIC).pushObject(Mockito.any(DummyStatusListener.class));
        // Retrieve the actual instance that was pushed
        java.util.List<Object> captured = new java.util.ArrayList<>();
        Mockito.doAnswer(invocation -> {
            captured.add(invocation.getArgument(0));
            return null;
        }).when(mockIC).pushObject(Mockito.any());

        // Re‑invoke to capture (the previous call already happened, so we need a fresh call)
        // Reset mock to capture the argument
        Mockito.reset(mockIC);
        Mockito.when(mockIC.getContext()).thenReturn(mockContext);
        handler.handle(mockIC, model);
        Mockito.verify(mockIC).pushObject(Mockito.any());

        assertEquals(1, captured.size());
        Object pushed = captured.get(0);
        assertTrue(pushed instanceof DummyStatusListener);
        DummyStatusListener listener = (DummyStatusListener) pushed;

        // Verify that the context was set on the listener
        assertSame(mockContext, listener.getContext());

        // Verify that the listener was started (LifeCycle.start() should have been called)
        assertTrue("Listener should be started", listener.isStarted());
    }
}
