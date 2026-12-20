package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setTopModel_4_STest {

    @Test
    public void testSetTopModel() throws Exception {
        // Arrange: create a mock Context (required by the constructor) and a mock Model instance
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        Model mockModel = Mockito.mock(Model.class);

        // Act: set the top model
        mic.setTopModel(mockModel);

        // Assert: the private field 'topModel' should now reference the mock instance
        Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
        topModelField.setAccessible(true);
        Object storedModel = topModelField.get(mic);
        assertSame("setTopModel should store the supplied model", mockModel, storedModel);

        // Act again: clear the top model by passing null
        mic.setTopModel(null);

        // Assert: the field should now be null
        Object clearedModel = topModelField.get(mic);
        assertNull("setTopModel(null) should clear the stored model", clearedModel);
    }
}
