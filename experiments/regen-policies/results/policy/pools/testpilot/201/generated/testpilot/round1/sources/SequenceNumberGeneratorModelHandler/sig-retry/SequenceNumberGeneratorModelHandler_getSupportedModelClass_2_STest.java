package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link SequenceNumberGeneratorModelHandler#getSupportedModelClass()}.
 */
public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // The handler requires a Context instance; ContextBase is a concrete implementation.
        SequenceNumberGeneratorModelHandler handler =
                new SequenceNumberGeneratorModelHandler(new ContextBase());

        Class<?> supportedClass = handler.getSupportedModelClass();

        // The handler should report that it supports SequenceNumberGeneratorModel.
        assertEquals("The supported model class should be SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, supportedClass);
    }
}
