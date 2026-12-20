package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link SerializeModelModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class SerializeModelModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);

        // Assert: basic sanity checks
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be a SerializeModelModelHandler",
                handler, Matchers.instanceOf(SerializeModelModelHandler.class));

        // Cast to the concrete type to inspect its state
        SerializeModelModelHandler concreteHandler = (SerializeModelModelHandler) handler;

        // Verify that the handler retained the supplied Context
        assertSame("Context should be the one supplied to makeInstance",
                mockContext, concreteHandler.getContext());

        // Verify that the handler created the correct Model instance
        Model model = concreteHandler.getModel();
        assertNotNull("Model should not be null", model);
        assertThat("Model should be a SerializeModelModel",
                model, Matchers.instanceOf(SerializeModelModel.class));

        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("Model name should be CoreConstants.SERIALIZE_MODEL",
                CoreConstants.SERIALIZE_MODEL, serializeModel.getName());
    }
}
