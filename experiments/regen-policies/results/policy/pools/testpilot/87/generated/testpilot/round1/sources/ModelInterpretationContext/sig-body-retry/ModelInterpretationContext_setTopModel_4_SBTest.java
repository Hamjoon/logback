package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ModelInterpretationContext#setTopModel(Model)}.
 */
public class ModelInterpretationContext_setTopModel_4_SBTest {

    @Test
    public void testSetTopModel() throws Exception {
        // Arrange: create a fresh context (required by the constructor) and a mock model
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        Model mockModel = Mockito.mock(Model.class);

        // Act: set the top model
        mic.setTopModel(mockModel);

        // Assert: the private field "topModel" now holds the same instance we passed
        Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
        topModelField.setAccessible(true);
        Object actual = topModelField.get(mic);
        assertSame("The topModel field should reference the model passed to setTopModel()", mockModel, actual);
    }
}
