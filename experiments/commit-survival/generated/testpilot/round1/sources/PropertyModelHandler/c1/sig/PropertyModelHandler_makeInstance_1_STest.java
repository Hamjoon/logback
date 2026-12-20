package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link PropertyModelHandler#makeInstance(Context, ModelInterpretationContext)}.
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

        // Use reflection to inspect the protected 'model' field inside the handler
        Field modelField = PropertyModelHandler.class.getDeclaredField("model");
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
