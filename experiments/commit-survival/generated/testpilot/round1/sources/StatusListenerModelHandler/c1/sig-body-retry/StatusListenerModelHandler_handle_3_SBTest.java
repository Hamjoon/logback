package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test that verifies the successful handling of a {@link StatusListenerModel}.
 * <ul>
 *   <li>The class name is resolved via {@code ModelInterpretationContext#getImport}.</li>
 *   <li>The listener is instantiated, added to the {@link StatusManager}, and pushed onto the
 *       interpretation context stack.</li>
 *   <li>If the listener implements {@link ContextAware}, the context is injected.</li>
 * </ul>
 */
public class StatusListenerModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // a dummy StatusListener that also implements ContextAware
        class DummyStatusListener implements StatusListener, ContextAware {
            private Context ctx;

            // ----- StatusListener ------------------------------------------------
            @Override
            public void addStatusEvent(ch.qos.logback.core.status.Status status) {
                // no‑op
            }

            // ----- LifeCycle (inherited via StatusListener) -----------------------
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

            // ----- ContextAware ---------------------------------------------------
            @Override
            public void setContext(Context context) {
                this.ctx = context;
            }

            @Override
            public Context getContext() {
                return this.ctx;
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
        }

        // mock the model that supplies the class name
        StatusListenerModel slModel = Mockito.mock(StatusListenerModel.class);
        Mockito.when(slModel.getClassName()).thenReturn(DummyStatusListener.class.getName());

        // mock the interpretation context
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);
        // import resolution simply returns the same name
        Mockito.when(ic.getImport(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // mock the Logback context and its status manager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        Mockito.when(statusManager.add(Mockito.any(StatusListener.class))).thenReturn(true);
        Mockito.when(ic.getContext()).thenReturn(context);

        // instantiate the handler under test
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        // ----- act -------------------------------------------------------------
        handler.handle(ic, slModel);

        // ----- assert ----------------------------------------------------------
        // verify that the listener was added to the status manager
        Mockito.verify(statusManager).add(Mockito.any(StatusListener.class));

        // capture the object pushed onto the interpretation context stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(ic).pushObject(pushCaptor.capture());
        Object pushed = pushCaptor.getValue();

        // it must be an instance of our dummy listener
        assertThat(pushed, instanceOf(DummyStatusListener.class));

        // and the context must have been injected (ContextAware contract)
        DummyStatusListener listenerInstance = (DummyStatusListener) pushed;
        assertSame("Context should be set on the listener", context, listenerInstance.getContext());
    }
}
