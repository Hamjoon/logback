package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Tests for {@link ShutdownHookModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
public class ShutdownHookModelHandler_postHandle_4_STest {

    /**
     * Verifies that {@code postHandle} creates the correct {@link ShutdownHook}
     * implementation (custom or default), sets the {@link Context} on it and
     * registers it with the {@link Context}.
     */
    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a real ContextBase spied on (so we can verify interactions)
        // -----------------------------------------------------------------
        ContextBase realContext = new ContextBase();
        ContextBase context = Mockito.spy(realContext);

        // -----------------------------------------------------------------
        // Arrange – a mock ModelInterpretationContext that returns the spied Context
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // -----------------------------------------------------------------
        // Arrange – a custom ShutdownHook implementation that records the Context
        // -----------------------------------------------------------------
        class MyShutdownHook extends ShutdownHookBase {
            private Context receivedContext;

            @Override
            public void setContext(Context ctx) {
                super.setContext(ctx);
                this.receivedContext = ctx;
            }

            Context getReceivedContext() {
                return receivedContext;
            }

            // required by ShutdownHookBase (via Runnable)
            @Override
            public void run() {
                // no‑op for the test
            }
        }

        // -----------------------------------------------------------------
        // 1) Test custom class handling
        // -----------------------------------------------------------------
        ShutdownHookModel customModel = new ShutdownHookModel();
        // the XML attribute is "class"; the generated model uses the setter name "setClazz"
        customModel.setClazz(MyShutdownHook.class.getName());

        // the handler needs the Context in its constructor
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);

        handler.postHandle(mic, customModel);

        // capture the hook that was registered with the context
        ArgumentCaptor<ShutdownHook> captor = ArgumentCaptor.forClass(ShutdownHook.class);
        Mockito.verify(context).addShutdownHook(captor.capture());

        ShutdownHook capturedHook = captor.getValue();
        assertTrue("The registered hook should be an instance of MyShutdownHook",
                capturedHook instanceof MyShutdownHook);
        // verify that the context was injected
        assertSame("The injected Context must be the spy Context",
                context, ((MyShutdownHook) capturedHook).getReceivedContext());

        // -----------------------------------------------------------------
        // 2) Test default handling (no class attribute)
        // -----------------------------------------------------------------
        // reset interactions on the spy for a clean verification
        Mockito.reset(context);

        ShutdownHookModel defaultModel = new ShutdownHookModel(); // no class attribute set

        handler.postHandle(mic, defaultModel);

        // capture the hook registered for the default case
        ArgumentCaptor<ShutdownHook> defaultCaptor = ArgumentCaptor.forClass(ShutdownHook.class);
        Mockito.verify(context).addShutdownHook(defaultCaptor.capture());

        ShutdownHook defaultHook = defaultCaptor.getValue();
        assertTrue("When no class is specified, a DefaultShutdownHook must be used",
                defaultHook instanceof DefaultShutdownHook);
        // the default hook also receives the context
        assertSame("The injected Context must be the spy Context for the default hook",
                context, ((DefaultShutdownHook) defaultHook).getContext());
    }
}
