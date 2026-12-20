package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests the default implementation of {@link ModelHandlerBase#postHandle(ModelInterpretationContext, Model)}.
 * The base implementation is expected to be a no‑op (i.e. it should not interact with the
 * {@link ModelInterpretationContext} or the {@link Model} and must not throw any exception).
 */
public class ModelHandlerBase_postHandle_3_STest {

    @Test
    public void testPostHandle() {
        // Create an anonymous concrete instance of the abstract ModelHandlerBase.
        ModelHandlerBase handler = new ModelHandlerBase() {
            // No overrides – we want to test the default behaviour.
        };

        // Mock the collaborators.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Invoke the method under test. It should complete without throwing.
        try {
            handler.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle threw an unexpected exception: " + e);
        }

        // Verify that the default implementation does not interact with the mocks.
        verifyNoInteractions(mic, model);
    }
}
