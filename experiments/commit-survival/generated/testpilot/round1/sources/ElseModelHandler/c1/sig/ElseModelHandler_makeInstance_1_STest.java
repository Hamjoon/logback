package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ElseModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock Context and ModelInterpretationContext
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ElseModelHandler.makeInstance(context, ic);

        // Assert: verify the returned handler is non‑null and of the expected type
        assertNotNull("makeInstance should return a non‑null handler", handler);
        assertTrue("Returned handler should be an instance of ElseModelHandler",
                handler instanceof ElseModelHandler);
    }
}
