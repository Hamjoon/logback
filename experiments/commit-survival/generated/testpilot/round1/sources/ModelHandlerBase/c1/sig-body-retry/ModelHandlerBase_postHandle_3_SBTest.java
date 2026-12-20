package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;

/**
 * Tests the default implementation of {@link ModelHandlerBase#postHandle(ModelInterpretationContext, Model)}.
 * The base implementation is a no‑op; the test verifies that it returns normally and does not
 * interact with the supplied arguments.
 */
public class ModelHandlerBase_postHandle_3_SBTest {

    @Test
    public void testPostHandle() {
        // Arrange: create a concrete instance of the abstract base class.
        // ModelHandlerBase requires a Context in its constructor and an implementation of the abstract
        // handle(...) method. We provide a mock Context and a no‑op handle implementation.
        Context mockContext = Mockito.mock(Context.class);
        ModelHandlerBase handler = new ModelHandlerBase(mockContext) {
            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                // No‑op implementation for the abstract method.
            }
        };

        // Mock collaborators
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act & Assert: the method must not throw any exception
        try {
            handler.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle should not throw, but threw: " + e);
        }

        // Verify that the method performed no interaction with the mocks
        Mockito.verifyNoInteractions(mic, model);
    }
}
