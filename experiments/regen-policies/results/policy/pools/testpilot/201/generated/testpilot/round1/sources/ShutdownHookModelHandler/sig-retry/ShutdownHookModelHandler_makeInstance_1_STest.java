package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ShutdownHookModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class ShutdownHookModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: a real Context implementation and a mocked ModelInterpretationContext
        Context context = new ContextBase();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(context, mic);

        // Assert: a non‑null handler of the expected type is returned
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ShutdownHookModelHandler",
                handler instanceof ShutdownHookModelHandler);

        // Assert: the context now contains a shutdown hook of the default type
        // The key used by ShutdownHookModelHandler is the literal "SHUTDOWN_HOOK"
        Object hookObj = context.getObject("SHUTDOWN_HOOK");
        assertNotNull("Context should contain a shutdown hook", hookObj);
        assertTrue("Shutdown hook should be a DefaultShutdownHook",
                hookObj instanceof DefaultShutdownHook);
    }
}
