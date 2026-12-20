package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SequenceNumberGeneratorModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class SequenceNumberGeneratorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // --------------------------------------------------------------------
        // Scenario 1 – a model that explicitly specifies a concrete generator class
        // --------------------------------------------------------------------
        SequenceNumberGeneratorModel explicitModel = new SequenceNumberGeneratorModel();
        explicitModel.setClassName(BasicSequenceNumberGenerator.class.getName());

        // The interpretation context should return the model we just built
        Mockito.when(mockIC.getModel()).thenReturn(explicitModel);

        // Invoke the method under test
        SequenceNumberGenerator generator1 = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockIC);

        // Verify that a non‑null instance was created and that it is of the expected type
        assertNotNull("Generator should not be null when class name is supplied", generator1);
        assertTrue("Generator should be an instance of BasicSequenceNumberGenerator",
                generator1 instanceof BasicSequenceNumberGenerator);

        // --------------------------------------------------------------------
        // Scenario 2 – a model without a class name (default handling)
        // --------------------------------------------------------------------
        SequenceNumberGeneratorModel defaultModel = new SequenceNumberGeneratorModel(); // no class name set
        Mockito.when(mockIC.getModel()).thenReturn(defaultModel);

        SequenceNumberGenerator generator2 = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockIC);

        // Verify that a non‑null instance was created and that the default implementation is used
        assertNotNull("Generator should not be null when class name is omitted", generator2);
        assertTrue("Generator should fall back to BasicSequenceNumberGenerator when no class name is supplied",
                generator2 instanceof BasicSequenceNumberGenerator);
    }
}
