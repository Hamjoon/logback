package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_makeInstance_1_STest {

    /**
     * A minimal {@link StatusListener} implementation used only for the purpose of this test.
     * It also implements {@link ContextAware} and {@link LifeCycle} because the real
     * {@code StatusListenerModelHandler} expects the instantiated listener to implement them.
     */
    public static class DummyStatusListener implements StatusListener, ContextAware, LifeCycle {

        private Context context;
        private boolean started = false;

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // ContextAware implementation (no‑op for the test)
        // -----------------------------------------------------------------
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
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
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

        // -----------------------------------------------------------------
        // LifeCycle implementation
        // -----------------------------------------------------------------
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
    public void testMakeInstance() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a model that points to our dummy listener class
        // -----------------------------------------------------------------
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName(DummyStatusListener.class.getName());

        // -----------------------------------------------------------------
        // Arrange – a real Context (so that the listener can receive it) and a
        //           mock ModelInterpretationContext (the handler does not use it
        //           for this particular test)
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // -----------------------------------------------------------------
        // Act – invoke the static factory method under test
        // -----------------------------------------------------------------
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(context, mic);
        assertNotNull("Handler must not be null", handler);
        assertTrue("Handler should be an instance of StatusListenerModelHandler",
                handler instanceof StatusListenerModelHandler);

        // -----------------------------------------------------------------
        // The handler does NOT receive the model via makeInstance; we set it
        // manually (as the real interpreter would do) so that startElement can
        // create the listener.
        // -----------------------------------------------------------------
        Field modelField = ModelHandlerBase.class.getDeclaredField("model");
        modelField.setAccessible(true);
        modelField.set(handler, model);

        // -----------------------------------------------------------------
        // Trigger the element processing – this is where the handler reads the
        // class name, instantiates the listener, injects the context and starts it.
        // -----------------------------------------------------------------
        Method startElement = handler.getClass().getDeclaredMethod("startElement");
        startElement.setAccessible(true);
        startElement.invoke(handler);

        // -----------------------------------------------------------------
        // Verify that the handler has instantiated the listener class and set
        // its context.
        // -----------------------------------------------------------------
        Field listenerField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        listenerField.setAccessible(true);
        Object listenerObj = listenerField.get(handler);
        assertNotNull("Listener instance must have been created", listenerObj);
        assertTrue("Listener must be an instance of DummyStatusListener",
                listenerObj instanceof DummyStatusListener);

        DummyStatusListener dummy = (DummyStatusListener) listenerObj;
        assertSame("Listener's context must be the same Context passed to makeInstance",
                context, dummy.getContext());

        // -----------------------------------------------------------------
        // Verify that the listener has been started (the handler starts it if it
        // implements LifeCycle).  This mirrors the behaviour of the real
        // implementation.
        // -----------------------------------------------------------------
        assertTrue("Listener should be started after handler creation", dummy.isStarted());
    }
}
