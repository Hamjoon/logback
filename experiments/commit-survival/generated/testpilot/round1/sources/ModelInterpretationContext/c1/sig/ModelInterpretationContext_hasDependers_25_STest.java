package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_hasDependers_25_STest {

    @Test
    public void testHasDependers() {
        // Arrange – create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(mockContext);

        // Act & Assert – initially there are no dependers for any name
        assertFalse("No dependers should be present for 'alpha' initially", mic.hasDependers("alpha"));
        assertFalse("No dependers should be present for 'beta' initially", mic.hasDependers("beta"));

        // Add a dependant relationship: 'alpha' is depended on by 'gamma'
        mic.addDepender("alpha", "gamma");

        // Verify that hasDependers now reports true for 'alpha' and still false for 'beta'
        assertTrue("After adding a dependant, 'alpha' should have dependers", mic.hasDependers("alpha"));
        assertFalse("Unrelated name 'beta' should still have no dependers", mic.hasDependers("beta"));

        // Add another dependant for the same dependee and verify the result stays true
        mic.addDepender("alpha", "delta");
        assertTrue("Multiple dependers should still cause hasDependers to return true", mic.hasDependers("alpha"));
    }
}
