package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context required by the handler's constructor
        ContextBase context = new ContextBase();

        // Act: instantiate the handler with the context and invoke the method under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be SequenceNumberGeneratorModel.class
        assertEquals(
                "The supported model class should be SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class,
                supportedClass
        );
    }
}
