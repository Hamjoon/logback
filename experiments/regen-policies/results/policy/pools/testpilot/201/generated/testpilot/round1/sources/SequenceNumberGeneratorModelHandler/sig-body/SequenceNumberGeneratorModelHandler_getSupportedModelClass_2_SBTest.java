package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();

        // Act: invoke the method we want to verify
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be SequenceNumberGeneratorModel.class
        assertEquals("The supported model class should be SequenceNumberGeneratorModel",
                     SequenceNumberGeneratorModel.class, supportedClass);
    }
}
