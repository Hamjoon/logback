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
        // Arrange: create mocks for Context and SaxEventInterpreter, then the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty initially", ic.isModelStackEmpty());

        // Act: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Assert: after pushing, the stack is no longer empty
        assertFalse("Model stack should not be empty after push", ic.isModelStackEmpty());

        // Act: pop the model back off
        ic.popModel();

        // Assert: the stack is empty again
        assertTrue("Model stack should be empty after pop", ic.isModelStackEmpty());
    }
}
