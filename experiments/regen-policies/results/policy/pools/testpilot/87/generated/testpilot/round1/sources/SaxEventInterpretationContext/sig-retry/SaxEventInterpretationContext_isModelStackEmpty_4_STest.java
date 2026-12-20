package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_isModelStackEmpty_4_STest {

    @Test
    public void testIsModelStackEmpty() {
        // Arrange: create mocks for Context and SaxEventInterpreter
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // SaxEventInterpretationContext has a constructor that accepts a Context and a SaxEventInterpreter.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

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
