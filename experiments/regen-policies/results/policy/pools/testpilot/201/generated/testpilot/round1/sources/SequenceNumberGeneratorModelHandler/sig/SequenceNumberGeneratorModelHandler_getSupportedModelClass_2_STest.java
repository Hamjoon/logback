package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link SequenceNumberGeneratorModelHandler#getSupportedModelClass()}.
 */
public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // The handler has a protected method, but we are in the same package,
        // so we can invoke it directly.
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();

        Class<?> supportedClass = handler.getSupportedModelClass();

        // The handler should report that it supports SequenceNumberGeneratorModel.
        assertEquals("The supported model class should be SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, supportedClass);
    }
}
