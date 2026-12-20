package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SequenceNumberGeneratorModelHandler#getSupportedModelClass()}.
 */
public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context required by the handler's constructor
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the handler and invoke the method under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be SequenceNumberGeneratorModel.class
        assertEquals("The supported model class should be SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, supportedClass);
    }
}
