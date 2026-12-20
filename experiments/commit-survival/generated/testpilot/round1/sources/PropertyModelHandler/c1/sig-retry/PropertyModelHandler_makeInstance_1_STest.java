package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Unit test for {@link PropertyModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The original test failed because it tried to obtain the {@code model} field
 * via {@code PropertyModelHandler.class.getDeclaredField("model")}.  The field
 * is actually declared in the superclass {@link ModelHandlerBase}, not in
 * {@code PropertyModelHandler} itself, so {@code getDeclaredField} threw a
 * {@code NoSuchFieldException}.  The test now accesses the field from the
 * correct class.
 */
public class PropertyModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler must be non‑null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of PropertyModelHandler",
                handler instanceof PropertyModelHandler);

        // Use reflection to inspect the protected 'model' field defined in the superclass
        Field modelField = ModelHandlerBase.class.getDeclaredField("model");
        modelField.setAccessible(true);
        Object modelObj = modelField.get(handler);

        // The model field should be a PropertyModel instance
        assertNotNull("The handler's model field should be initialised", modelObj);
        assertTrue("The handler's model should be a PropertyModel",
                modelObj instanceof PropertyModel);

        PropertyModel propertyModel = (PropertyModel) modelObj;

        // By default the PropertyModel should have no name/value set
        assertNull("PropertyModel name should be null initially", propertyModel.getName());
        assertNull("PropertyModel value should be null initially", propertyModel.getValue());
    }
}
