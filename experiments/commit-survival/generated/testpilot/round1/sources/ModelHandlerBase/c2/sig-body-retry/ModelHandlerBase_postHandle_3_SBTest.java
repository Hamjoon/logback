package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link ModelHandlerBase#postHandle(ModelInterpretationContext, Model)}.
 * The base implementation is a no‑op, so the test verifies that invoking it does not
 * throw an exception and does not interact with the supplied arguments.
 */
public class ModelHandlerBase_postHandle_3_SBTest {

    @Test
    public void testPostHandle() {
        // Mock the required Context for the ModelHandlerBase constructor.
        Context baseContext = Mockito.mock(Context.class);

        // Create an anonymous concrete subclass of the abstract ModelHandlerBase.
        ModelHandlerBase handler = new ModelHandlerBase(baseContext) {
            @Override
            public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
                // No additional behaviour – we rely on the base implementation.
            }
        };

        // Mock collaborators.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Invoke the method under test. It should complete silently.
        try {
            handler.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle should not throw any exception, but threw: " + e);
        }

        // Verify that the base implementation performed no interactions with the mocks.
        Mockito.verifyNoInteractions(mic, model);
    }
}
