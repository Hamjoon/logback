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
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;

/**
 * Tests for {@link ShutdownHookModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class ShutdownHookModelHandler_makeInstance_1_STest {

    /**
     * Verify that {@code makeInstance} creates a {@link ShutdownHookModelHandler},
     * instantiates the shutdown hook class specified in the model and registers it
     * with the supplied {@link Context}.
     */
    @Test
    public void testMakeInstance() {
        // ----- arrange -------------------------------------------------------
        // Mock the Context so we can verify interaction.
        Context mockContext = Mockito.mock(Context.class);

        // Mock the ModelInterpretationContext to return a ShutdownHookModel.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        ShutdownHookModel model = new ShutdownHookModel();
        // Use a custom shutdown‑hook class defined below.
        model.setClassName(MyShutdownHook.class.getName());
        Mockito.when(mic.getModel()).thenReturn(model);

        // ----- act -----------------------------------------------------------
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(mockContext, mic);

        // ----- assert ---------------------------------------------------------
        // The factory must return a non‑null handler of the correct type.
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be a ShutdownHookModelHandler",
                handler, Matchers.instanceOf(ShutdownHookModelHandler.class));

        // The context must have been asked to add the instantiated hook.
        Mockito.verify(mockContext).addShutdownHook(Mockito.argThat(
                hook -> hook != null && hook.getClass().equals(MyShutdownHook.class)));
    }

    /**
     * Simple custom shutdown hook used for the test. It extends {@link ShutdownHookBase}
     * and provides a no‑arg constructor so that {@link OptionHelper#instantiateByClassName}
     * can create an instance via reflection.
     */
    public static class MyShutdownHook extends ShutdownHookBase {
        public MyShutdownHook() {
            // no‑arg constructor required for reflective instantiation
        }

        @Override
        public void stop() {
            // No operation – this is just a test stub.
        }
    }
}
