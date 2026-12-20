package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setTopModel_4_STest {

    @Test
    public void testSetTopModel() throws Exception {
        // Arrange: create a fresh context and a mock model
        ModelInterpretationContext mic = new ModelInterpretationContext();
        Model mockModel = Mockito.mock(Model.class);

        // Act: set the top model
        mic.setTopModel(mockModel);

        // Assert: the private field "topModel" now holds the mock instance
        Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
        topModelField.setAccessible(true);
        Object fieldValue = topModelField.get(mic);
        assertSame("setTopModel should store the supplied model", mockModel, fieldValue);

        // Act: set the top model to null
        mic.setTopModel(null);

        // Assert: the field is cleared (null)
        Object clearedValue = topModelField.get(mic);
        assertNull("setTopModel(null) should clear the stored model", clearedValue);
    }
}
