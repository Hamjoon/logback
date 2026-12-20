package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ShutdownHookModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ShutdownHookModelHandler_handle_3_STest {

    /**
     * Verifies that {@link ShutdownHookModelHandler} registers a {@link DefaultShutdownHook}
     * when the model does not specify a class name, and registers a user‑provided
     * {@link ShutdownHook} implementation when a class name is supplied.
     */
    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Common test fixtures
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();

        // -----------------------------------------------------------------
        // 1) No class attribute -> DefaultShutdownHook must be registered
        // -----------------------------------------------------------------
        ShutdownHookModel defaultModel = Mockito.mock(ShutdownHookModel.class);
        Mockito.when(defaultModel.getClassName()).thenReturn(null); // no "class" attribute

        handler.handle(mic, defaultModel);

        // Verify that a DefaultShutdownHook (or a subclass thereof) was passed to the context
        Mockito.verify(context).registerShutdownHook(Mockito.argThat(
                hook -> hook instanceof DefaultShutdownHook));

        // Reset the mock to isolate the next verification
        Mockito.reset(context);

        // -----------------------------------------------------------------
        // 2) Custom class attribute -> custom ShutdownHook must be instantiated
        // -----------------------------------------------------------------
        ShutdownHookModel customModel = Mockito.mock(ShutdownHookModel.class);
        Mockito.when(customModel.getClassName()).thenReturn(TestHook.class.getName());

        handler.handle(mic, customModel);

        // Verify that an instance of the custom hook was registered
        Mockito.verify(context).registerShutdownHook(Mockito.argThat(
                hook -> hook instanceof TestHook));
    }

    /**
     * Simple custom {@link ShutdownHook} implementation used for the
     * “custom class” branch of the test.
     */
    public static class TestHook extends ShutdownHookBase {
        // No additional behaviour required for the test
    }
}
