package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link SerializeModelModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class SerializeModelModelHandler_makeInstance_1_STest {

    /**
     * Helper that uses reflection to read a private field.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "' on " + target, e);
        }
    }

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

        // -----------------------------------------------------------------
        // The original test tried to call concreteHandler.getModel(), but
        // SerializeModelModelHandler does not expose such a method.  We
        // retrieve the private 'model' field via reflection instead.
        // -----------------------------------------------------------------
        Model model = (Model) getPrivateField(concreteHandler, "model");
        assertNotNull("Model should not be null", model);
        assertThat("Model should be a SerializeModelModel",
                model, Matchers.instanceOf(SerializeModelModel.class));

        SerializeModelModel serializeModel = (SerializeModelModel) model;

        // The constant CoreConstants.SERIALIZE_MODEL does not exist in the
        // current Logback version.  The element name for a SerializeModel
        // is defined by the model itself and is the literal string
        // "serializeModel".  We therefore assert against that literal.
        assertEquals("Model name should be \"serializeModel\"",
                "serializeModel", serializeModel.getName());
    }
}
