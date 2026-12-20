package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SequenceNumberGeneratorModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that the static factory method returns a non‑null handler of the expected
 * concrete type and that the handler holds a {@link SequenceNumberGeneratorModel} instance.
 */
public class SequenceNumberGeneratorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange – create mocks for the required collaborators.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);

        // The handler expects the interpretation context to supply a model.
        // We provide a fresh SequenceNumberGeneratorModel instance.
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        Mockito.when(mockInterpretationContext.getModel()).thenReturn(model);

        // Act – invoke the static factory method.
        Object handlerObj = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockInterpretationContext);

        // Assert – the returned object must be a non‑null instance of the concrete handler class.
        assertNotNull("makeInstance should not return null", handlerObj);
        assertThat(handlerObj, instanceOf(SequenceNumberGeneratorModelHandler.class));

        // Cast to the concrete type to inspect its internal state.
        SequenceNumberGeneratorModelHandler handler = (SequenceNumberGeneratorModelHandler) handlerObj;

        // The handler should retain the model supplied by the interpretation context.
        assertNotNull("Handler's model should not be null", handler.getModel());
        assertThat(handler.getModel(), sameInstance(model));
        assertThat(handler.getModel(), instanceOf(SequenceNumberGeneratorModel.class));
    }
}
