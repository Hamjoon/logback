package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setTopModel_4_STest {

    @Test
    public void testSetTopModel() {
        // Arrange: create the collaborators required by the constructor
        Context context = Mockito.mock(Context.class);
        DefaultNestedComponentRegistry registry = Mockito.mock(DefaultNestedComponentRegistry.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);

        // Create the object under test
        ModelInterpretationContext mic = new ModelInterpretationContext(context, registry, cache);

        // Create a mock Model to be set as the top model
        Model topModel = Mockito.mock(Model.class);

        // Act: set the top model
        mic.setTopModel(topModel);

        // Assert: the private field 'topModel' now holds the same instance
        try {
            Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
            topModelField.setAccessible(true);
            Object actual = topModelField.get(mic);
            assertSame("The topModel field should reference the model passed to setTopModel()", topModel, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access or read the 'topModel' field via reflection: " + e);
        }
    }
}
