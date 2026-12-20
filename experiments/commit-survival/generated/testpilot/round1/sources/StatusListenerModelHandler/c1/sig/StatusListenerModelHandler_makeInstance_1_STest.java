package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link StatusListenerModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class StatusListenerModelHandler_makeInstance_1_STest {

    /**
     * A simple {@link StatusListener} implementation that also implements {@link ContextAware}
     * and {@link LifeCycle}. It records whether {@code start()} has been invoked.
     */
    public static class DummyStatusListener implements StatusListener, ContextAware, LifeCycle {

        private Context context;
        private boolean started = false;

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
    public void testMakeInstance() {
        // ----- arrange -------------------------------------------------------
        // mock Context (no behaviour needed, just a placeholder)
        Context mockContext = Mockito.mock(Context.class);

        // create a StatusListenerModel that points to our DummyStatusListener class
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName(DummyStatusListener.class.getName());

        // mock ModelInterpretationContext to return the model above
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getModel()).thenReturn((Model) model);

        // ----- act -----------------------------------------------------------
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mic);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Handler should not be null", handler);
        // The handler should be an instance of StatusListenerModelHandler
        assertTrue("Handler should be a StatusListenerModelHandler",
                handler instanceof StatusListenerModelHandler);

        // Retrieve the object created by the handler
        Object createdObj = ((StatusListenerModelHandler) handler).getObject();
        assertNotNull("Created object should not be null", createdObj);
        assertTrue("Created object should be a StatusListener",
                createdObj instanceof StatusListener);
        assertTrue("Created object should be our DummyStatusListener",
                createdObj instanceof DummyStatusListener);

        DummyStatusListener dummy = (DummyStatusListener) createdObj;

        // Verify that the context was injected
        assertSame("Context should be set on the listener", mockContext, dummy.getContext());

        // Verify that the listener was started (LifeCycle.start() should have been called)
        assertTrue("Listener should be started", dummy.isStarted());

        // Verify that OptionHelper was used to instantiate the class (indirectly by checking
        // that the class name matches)
        assertThat(dummy.getClass().getName(), Matchers.equalTo(DummyStatusListener.class.getName()));
    }
}
