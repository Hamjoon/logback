package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setTopModel_4_SBTest {

    @Test
    public void testSetTopModel() throws Exception {
        // Arrange: create a mock Context and the object under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to access the private 'topModel' field
        Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
        topModelField.setAccessible(true);

        // Act & Assert 1: set a non‑null model and verify it is stored
        Model mockModel = Mockito.mock(Model.class);
        mic.setTopModel(mockModel);
        assertSame("The topModel field should contain the model that was set",
                mockModel, topModelField.get(mic));

        // Act & Assert 2: set null and verify the field is cleared
        mic.setTopModel(null);
        assertNull("The topModel field should be null after setting null",
                topModelField.get(mic));
    }
}
