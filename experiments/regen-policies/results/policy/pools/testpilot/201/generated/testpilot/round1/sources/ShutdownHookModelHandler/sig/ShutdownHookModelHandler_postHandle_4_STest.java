package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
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
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockMic.getContext()).thenReturn(mockContext);

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();

        // --------------------------------------------------------------------
        // 1) Default shutdown hook (no class name)
        // --------------------------------------------------------------------
        ShutdownHookModel defaultModel = new ShutdownHookModel(); // className == null

        handler.postHandle(mockMic, defaultModel);

        ArgumentCaptor<ShutdownHook> captor = ArgumentCaptor.forClass(ShutdownHook.class);
        Mockito.verify(mockContext).addShutdownHook(captor.capture());

        ShutdownHook capturedHook = captor.getValue();
        assertThat("The registered hook should be a DefaultShutdownHook",
                capturedHook, instanceOf(DefaultShutdownHook.class));

        // Reset mock to verify the second scenario independently
        Mockito.reset(mockContext);

        // --------------------------------------------------------------------
        // 2) Custom shutdown hook (explicit class name)
        // --------------------------------------------------------------------
        // Register the fully‑qualified name of the test hook class
        ShutdownHookModel customModel = new ShutdownHookModel();
        customModel.setClassName(TestHook.class.getName());

        handler.postHandle(mockMic, customModel);

        Mockito.verify(mockContext).addShutdownHook(captor.capture());
        capturedHook = captor.getValue();

        assertThat("The registered hook should be an instance of the custom TestHook",
                capturedHook, instanceOf(TestHook.class));

        // The custom hook extends ShutdownHookBase which implements ContextAware;
        // after postHandle it must have the same context that the MIC supplied.
        TestHook testHook = (TestHook) capturedHook;
        assertSame("The custom hook must have received the same Context",
                mockContext, testHook.getContext());
    }

    /**
     * Simple custom shutdown hook used for the second part of the test.
     * It extends {@link ShutdownHookBase} so that it inherits the
     * {@code setContext/getContext} behaviour.
     */
    public static class TestHook extends ShutdownHookBase {
        // No additional behaviour required for the test.
    }
}
