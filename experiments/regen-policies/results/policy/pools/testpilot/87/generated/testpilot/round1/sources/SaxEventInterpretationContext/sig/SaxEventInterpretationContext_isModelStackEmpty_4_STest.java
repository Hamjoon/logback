package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_isModelStackEmpty_4_STest {

    @Test
    public void testIsModelStackEmpty() {
        // Arrange: create a mock Context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        // SaxEventInterpretationContext has a constructor that accepts a Context and a filename.
        // The filename is not used by the method under test, so we can pass any string.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, "dummy.xml");

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty initially", ic.isModelStackEmpty());

        // Act: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Assert: after pushing, the stack is no longer empty
        assertFalse("Model stack should not be empty after pushModel", ic.isModelStackEmpty());

        // Act: pop the model back off the stack
        ic.popModel();

        // Assert: the stack is empty again
        assertTrue("Model stack should be empty after popModel", ic.isModelStackEmpty());
    }
}
