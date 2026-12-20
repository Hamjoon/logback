package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests the default implementation of {@link ModelHandlerBase#postHandle(ModelInterpretationContext, Model)}.
 * The base implementation is a no‑op, so the test verifies that invoking it does not
 * throw an exception and does not interact with the supplied {@link ModelInterpretationContext}.
 */
public class ModelHandlerBase_postHandle_3_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Mock a Context required by the ModelHandlerBase constructor.
        Context context = Mockito.mock(Context.class);

        // Create a minimal concrete subclass of ModelHandlerBase.
        ModelHandlerBase handler = new ModelHandlerBase(context) {
            @Override
            public Class<? extends Model> getModelClass() {
                // The concrete type is irrelevant for this test.
                return Model.class;
            }

            @Override
            public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
                // No‑op implementation – we are only interested in postHandle().
            }
        };

        // Mock the collaborators.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Invoke the method under test. It should complete without throwing.
        handler.postHandle(mic, model);

        // Verify that the default implementation does not touch the context.
        Mockito.verifyNoMoreInteractions(mic);
    }
}
