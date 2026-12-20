package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context (required by the handler's constructor)
        Context mockContext = Mockito.mock(Context.class);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);

        // Act: retrieve the supported model class
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: it must be SequenceNumberGeneratorModel.class
        assertEquals("The supported model class should be SequenceNumberGeneratorModel",
                     SequenceNumberGeneratorModel.class, supportedClass);
    }
}
