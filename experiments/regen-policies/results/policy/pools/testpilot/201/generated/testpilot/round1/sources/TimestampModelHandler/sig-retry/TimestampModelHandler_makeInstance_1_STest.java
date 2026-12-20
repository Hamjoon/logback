package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link TimestampModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class TimestampModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create a real Context and a mocked ModelInterpretationContext
        Context context = new ContextBase();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(context, mic);

        // Assert: the handler must be non‑null and be an instance of TimestampModelHandler
        assertNotNull("makeInstance should return a non‑null handler", handler);
        assertTrue("The handler should be an instance of TimestampModelHandler",
                handler instanceof TimestampModelHandler);
        // Optional: verify that the handler is bound to the correct model class via its class name
        assertEquals("The handler class should be TimestampModelHandler",
                TimestampModelHandler.class, handler.getClass());
    }
}
