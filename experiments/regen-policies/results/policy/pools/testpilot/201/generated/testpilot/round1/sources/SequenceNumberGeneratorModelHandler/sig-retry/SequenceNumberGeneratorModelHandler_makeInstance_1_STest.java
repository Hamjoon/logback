package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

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

        // Invoke the method under test – it returns a ModelHandlerBase instance
        ModelHandlerBase<?> handler1 = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockIC);
        Object obj1 = handler1.getObject();

        // Verify that a non‑null instance was created and that it is of the expected type
        assertNotNull("Generator should not be null when class name is supplied", obj1);
        assertTrue("Generator should be an instance of BasicSequenceNumberGenerator",
                obj1 instanceof BasicSequenceNumberGenerator);
        SequenceNumberGenerator generator1 = (SequenceNumberGenerator) obj1;

        // --------------------------------------------------------------------
        // Scenario 2 – a model without a class name (default handling)
        // --------------------------------------------------------------------
        SequenceNumberGeneratorModel defaultModel = new SequenceNumberGeneratorModel(); // no class name set
        Mockito.when(mockIC.getModel()).thenReturn(defaultModel);

        ModelHandlerBase<?> handler2 = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockIC);
        Object obj2 = handler2.getObject();

        // Verify that a non‑null instance was created and that the default implementation is used
        assertNotNull("Generator should not be null when class name is omitted", obj2);
        assertTrue("Generator should fall back to BasicSequenceNumberGenerator when no class name is supplied",
                obj2 instanceof BasicSequenceNumberGenerator);
        SequenceNumberGenerator generator2 = (SequenceNumberGenerator) obj2;

        // Additional sanity checks (optional)
        assertEquals("Both generators should be of the same concrete type",
                generator1.getClass(), generator2.getClass());
    }
}
