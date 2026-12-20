package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test only verifies that the static factory method returns a non‑null
 * {@link ImplicitModelHandler} instance and that the returned object is of the
 * expected type.  The method is exercised with mocked {@link Context} and
 * {@link ModelInterpretationContext} instances because the real implementations
 * are heavyweight and not required for this unit‑level verification.
 */
public class ImplicitModelHandler_makeInstance_2_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);

        // Assert: a non‑null handler of the correct type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an ImplicitModelHandler",
                handler instanceof ImplicitModelHandler);
    }
}
