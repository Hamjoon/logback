package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;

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
        // Arrange – a mock ModelInterpretationContext that returns a mock Context
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // -----------------------------------------------------------------
        // Arrange – a custom ShutdownHook implementation that records the Context
        // -----------------------------------------------------------------
        class MyShutdownHook extends ShutdownHookBase {
            private Context receivedContext;

            @Override
            public void setContext(Context context) {
                super.setContext(context);
                this.receivedContext = context;
            }

            Context getReceivedContext() {
                return receivedContext;
            }
        }

        // -----------------------------------------------------------------
        // 1) Test custom class handling
        // -----------------------------------------------------------------
        ShutdownHookModel customModel = new ShutdownHookModel();
        // the attribute name in the XML is "class", the generated model follows the same naming
        customModel.setClass(MyShutdownHook.class.getName());

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();

        handler.postHandle(mic, customModel);

        // capture the hook that was registered with the context
        ArgumentCaptor<ShutdownHook> captor = ArgumentCaptor.forClass(ShutdownHook.class);
        Mockito.verify(mockContext).addShutdownHook(captor.capture());

        ShutdownHook capturedHook = captor.getValue();
        assertTrue("The registered hook should be an instance of MyShutdownHook",
                capturedHook instanceof MyShutdownHook);
        // verify that the context was injected
        assertSame("The injected Context must be the mock Context",
                mockContext, ((MyShutdownHook) capturedHook).getReceivedContext());

        // -----------------------------------------------------------------
        // 2) Test default handling (no class attribute)
        // -----------------------------------------------------------------
        // reset interactions on the mock context for a clean verification
        Mockito.reset(mockContext);

        ShutdownHookModel defaultModel = new ShutdownHookModel(); // no class attribute set

        handler.postHandle(mic, defaultModel);

        // capture the hook registered for the default case
        ArgumentCaptor<ShutdownHook> defaultCaptor = ArgumentCaptor.forClass(ShutdownHook.class);
        Mockito.verify(mockContext).addShutdownHook(defaultCaptor.capture());

        ShutdownHook defaultHook = defaultCaptor.getValue();
        assertTrue("When no class is specified, a DefaultShutdownHook must be used",
                defaultHook instanceof DefaultShutdownHook);
        // the default hook also receives the context
        assertSame("The injected Context must be the mock Context for the default hook",
                mockContext, ((DefaultShutdownHook) defaultHook).getContext());
    }
}
