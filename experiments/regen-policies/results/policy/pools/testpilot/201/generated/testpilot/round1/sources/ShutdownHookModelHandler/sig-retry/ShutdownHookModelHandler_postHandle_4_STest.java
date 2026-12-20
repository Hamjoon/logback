package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LoggerContext;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link ShutdownHookModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
public class ShutdownHookModelHandler_postHandle_4_STest {

    /**
     * Verifies that {@code postHandle} registers a {@link DefaultShutdownHook}
     * when the model does not specify a class name, and that it registers a
     * user‑provided {@link ShutdownHook} implementation when a class name is
     * supplied. The test also checks that the created hook receives the same
     * {@link Context} instance that the {@link ModelInterpretationContext}
     * supplies.
     */
    @Test
    public void testPostHandle() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – common mocks
        // --------------------------------------------------------------------
        // Use a real LoggerContext (which implements Context) and spy on it
        LoggerContext realContext = new LoggerContext();
        LoggerContext context = Mockito.spy(realContext);

        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // The handler requires a Context in its constructor
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);

        // --------------------------------------------------------------------
        // 1) Default shutdown hook (no class name)
        // --------------------------------------------------------------------
        ShutdownHookModel defaultModel = new ShutdownHookModel(); // className == null

        handler.postHandle(mic, defaultModel);

        ArgumentCaptor<ShutdownHook> captor = ArgumentCaptor.forClass(ShutdownHook.class);
        Mockito.verify(context).addShutdownHook(captor.capture());

        ShutdownHook capturedHook = captor.getValue();
        assertThat("The registered hook should be a DefaultShutdownHook",
                capturedHook, instanceOf(DefaultShutdownHook.class));

        // Reset the spy to verify the second scenario independently
        Mockito.reset(context);

        // --------------------------------------------------------------------
        // 2) Custom shutdown hook (explicit class name)
        // --------------------------------------------------------------------
        ShutdownHookModel customModel = new ShutdownHookModel();
        customModel.setClassName(TestHook.class.getName());

        handler.postHandle(mic, customModel);

        Mockito.verify(context).addShutdownHook(captor.capture());
        capturedHook = captor.getValue();

        assertThat("The registered hook should be an instance of the custom TestHook",
                capturedHook, instanceOf(TestHook.class));

        // The custom hook extends ShutdownHookBase which implements ContextAware;
        // after postHandle it must have the same context that the MIC supplied.
        TestHook testHook = (TestHook) capturedHook;
        assertSame("The custom hook must have received the same Context",
                context, testHook.getContext());
    }

    /**
     * Simple custom shutdown hook used for the second part of the test.
     * It extends {@link ShutdownHookBase} so that it inherits the
     * {@code setContext/getContext} behaviour.
     */
    public static class TestHook extends ShutdownHookBase {
        @Override
        public void run() {
            // No‑op implementation for testing purposes.
        }
    }
}
