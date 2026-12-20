package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code ThenModelHandler.makeInstance(Context, ModelInterpretationContext)}.
 *
 * The method is expected to return a non‑null {@link ModelHandlerBase} instance that is
 * specifically a {@link ThenModelHandler}.  The test supplies a minimal mock
 * {@link ModelInterpretationContext} that pretends to be processing a {@link ThenModel}
 * and verifies that the returned handler is of the correct type.
 */
public class ThenModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // The handler expects the current model to be a ThenModel.
        // We therefore stub getModel() to return a fresh ThenModel instance.
        Mockito.when(mockIC.getModel()).thenReturn(new ThenModel());

        // Act: invoke the static factory method.
        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the handler must be non‑null and of the exact type ThenModelHandler.
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);
    }
}
