package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setTopModel_4_SBTest {

    @Test
    public void testSetTopModel() throws Exception {
        // Arrange: create the context and a mock Model
        ModelInterpretationContext mic = new ModelInterpretationContext();
        Model mockModel = Mockito.mock(Model.class);

        // Act: set the top model
        mic.setTopModel(mockModel);

        // Assert: the private field 'topModel' now holds the mock instance
        Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
        topModelField.setAccessible(true);
        Object fieldValue = topModelField.get(mic);
        assertSame("The topModel field should reference the model passed to setTopModel", mockModel, fieldValue);
    }
}
