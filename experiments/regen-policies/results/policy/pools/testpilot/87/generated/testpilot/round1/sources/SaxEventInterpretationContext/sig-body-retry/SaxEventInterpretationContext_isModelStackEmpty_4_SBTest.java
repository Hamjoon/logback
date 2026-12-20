package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#isModelStackEmpty()}.
 */
public class SaxEventInterpretationContext_isModelStackEmpty_4_SBTest {

    @Test
    public void testIsModelStackEmpty() {
        // Arrange: create a context with an empty model stack
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // The stack should be empty right after construction
        assertTrue("Model stack should be empty initially", ic.isModelStackEmpty());

        // Act: push a mock model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Assert: the stack is no longer empty
        assertFalse("Model stack should not be empty after pushing a model", ic.isModelStackEmpty());

        // Act: pop the model off the stack
        ic.popModel();

        // Assert: the stack is empty again
        assertTrue("Model stack should be empty after popping the model", ic.isModelStackEmpty());
    }
}
