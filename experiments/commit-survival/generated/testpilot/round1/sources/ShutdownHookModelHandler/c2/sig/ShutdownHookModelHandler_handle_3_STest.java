package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link ShutdownHookModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ShutdownHookModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // ----- arrange -------------------------------------------------------
        // Mock the Context that will receive the shutdown hook
        Context mockContext = Mockito.mock(Context.class);

        // Mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // Create a real ShutdownHookModel with no "class" attribute – this should
        // cause the handler to install the default shutdown hook.
        ShutdownHookModel model = new ShutdownHookModel();

        // ----- act -----------------------------------------------------------
        new ShutdownHookModelHandler().handle(mic, model);

        // ----- assert ---------------------------------------------------------
        // Capture the argument passed to Context.addShutdownHook(...)
        ArgumentCaptor<ShutdownHook> captor = ArgumentCaptor.forClass(ShutdownHook.class);
        Mockito.verify(mockContext).addShutdownHook(captor.capture());

        // The handler must have added a DefaultShutdownHook instance
        ShutdownHook addedHook = captor.getValue();
        assertNotNull("A shutdown hook should have been added", addedHook);
        assertThat("The added hook should be a DefaultShutdownHook",
                addedHook, instanceOf(DefaultShutdownHook.class));
    }
}
