package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link ModelHandlerBase#postHandle(ModelInterpretationContext, Model)}.
 * The base implementation is a no‑op, so the test verifies that invoking it does not
 * interact with the supplied {@link ModelInterpretationContext} or {@link Model} and does not throw.
 */
public class ModelHandlerBase_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: create mocks for the parameters
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Context context = Mockito.mock(Context.class);

        // Create a concrete instance of the abstract base class via an anonymous subclass.
        // We pass a mock Context to satisfy the required constructor and provide a no‑op
        // implementation of the abstract handle method.
        ModelHandlerBase handler = new ModelHandlerBase(context) {
            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                // No‑op: we only want to test postHandle's default behaviour.
            }
        };

        // Act: invoke the method under test
        handler.postHandle(mic, model);

        // Assert: the base implementation should not have touched the mocks
        Mockito.verifyNoInteractions(mic, model);
    }
}
